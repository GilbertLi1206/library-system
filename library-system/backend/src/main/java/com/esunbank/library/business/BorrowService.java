package com.esunbank.library.business;

import com.esunbank.library.common.constant.ResultCode;
import com.esunbank.library.common.exception.BusinessException;
import com.esunbank.library.data.BorrowRepository;
import com.esunbank.library.presentation.dto.BorrowingRecordDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 借還書業務層。
 *
 * 交易邊界：sp_borrow_book 與 sp_return_book SP 內部已含 START TRANSACTION / COMMIT / ROLLBACK；
 * 此處 @Transactional 作為防禦縱深（若未來 Service 擴展呼叫多個 Repository）。
 *
 * user_id 一律從 JWT 取得（由 Controller 傳入），不接受前端 body 傳入，防止越權操作。
 */
@Service
public class BorrowService {

    private final BorrowRepository borrowRepository;

    public BorrowService(BorrowRepository borrowRepository) {
        this.borrowRepository = borrowRepository;
    }

    /**
     * 借書：呼叫 sp_borrow_book，SP 內以 FOR UPDATE 鎖定庫存列防止並行。
     * @param userId      從 JWT 解析出的使用者 ID
     * @param inventoryId 要借的庫存 ID
     */
    @Transactional
    public void borrowBook(Long userId, Long inventoryId) {
        int code = borrowRepository.borrowBook(userId, inventoryId);
        switch (code) {
            case ResultCode.SUCCESS     -> { /* 成功，無需動作 */ }
            case ResultCode.NOT_FOUND   ->
                throw new BusinessException(ResultCode.NOT_FOUND, "找不到指定的庫存書籍");
            case ResultCode.WRONG_STATUS ->
                throw new BusinessException(ResultCode.WRONG_STATUS, "此書目前無法借閱（非在庫狀態）");
            default ->
                throw new BusinessException(ResultCode.SYSTEM_ERROR, "借書作業發生系統錯誤");
        }
    }

    /**
     * 還書：呼叫 sp_return_book，SP 內驗證借閱人身份後更新狀態與歸還時間。
     * @param userId      從 JWT 解析出的使用者 ID
     * @param inventoryId 要還的庫存 ID
     */
    @Transactional
    public void returnBook(Long userId, Long inventoryId) {
        int code = borrowRepository.returnBook(userId, inventoryId);
        switch (code) {
            case ResultCode.SUCCESS   -> { /* 成功 */ }
            case ResultCode.NOT_FOUND ->
                throw new BusinessException(ResultCode.NOT_FOUND, "找不到此書的進行中借閱紀錄");
            case ResultCode.NOT_OWNER ->
                throw new BusinessException(ResultCode.NOT_OWNER, "您無法歸還他人借閱的書籍");
            default ->
                throw new BusinessException(ResultCode.SYSTEM_ERROR, "還書作業發生系統錯誤");
        }
    }

    /**
     * 查詢當前登入使用者的借閱紀錄。
     * @param userId 從 JWT 解析出的使用者 ID
     */
    public List<BorrowingRecordDto> listUserRecords(Long userId) {
        return borrowRepository.listUserRecords(userId);
    }
}
