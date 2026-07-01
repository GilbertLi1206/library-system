package com.esunbank.library;

import com.esunbank.library.business.BorrowService;
import com.esunbank.library.common.constant.ResultCode;
import com.esunbank.library.common.exception.BusinessException;
import com.esunbank.library.data.BorrowRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * BorrowService 單元測試（Mockito Mock，不需要真實資料庫）。
 */
@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BorrowRepository borrowRepository;

    @InjectMocks
    private BorrowService borrowService;

    // ----------------------------------------------------------------
    // 測試 1：借書成功（在庫書籍）
    // ----------------------------------------------------------------
    @Test
    @DisplayName("borrowBook - 在庫書籍應借閱成功（不拋例外）")
    void borrowBook_success() {
        when(borrowRepository.borrowBook(1L, 5L)).thenReturn(ResultCode.SUCCESS);

        assertThatCode(() -> borrowService.borrowBook(1L, 5L))
                .doesNotThrowAnyException();

        verify(borrowRepository).borrowBook(1L, 5L);
    }

    // ----------------------------------------------------------------
    // 測試 2：借書失敗 — 狀態非「在庫」
    // ----------------------------------------------------------------
    @Test
    @DisplayName("borrowBook - 非在庫狀態應拋出 BusinessException(-2)")
    void borrowBook_wrongStatus() {
        when(borrowRepository.borrowBook(1L, 5L)).thenReturn(ResultCode.WRONG_STATUS);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> borrowService.borrowBook(1L, 5L));
        assertThat(ex.getCode()).isEqualTo(ResultCode.WRONG_STATUS);
        assertThat(ex.getMessage()).contains("無法借閱");
    }

    // ----------------------------------------------------------------
    // 測試 3：借書失敗 — 查無此庫存
    // ----------------------------------------------------------------
    @Test
    @DisplayName("borrowBook - 查無庫存應拋出 BusinessException(-1)")
    void borrowBook_notFound() {
        when(borrowRepository.borrowBook(1L, 999L)).thenReturn(ResultCode.NOT_FOUND);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> borrowService.borrowBook(1L, 999L));
        assertThat(ex.getCode()).isEqualTo(ResultCode.NOT_FOUND);
    }

    // ----------------------------------------------------------------
    // 測試 4：還書成功
    // ----------------------------------------------------------------
    @Test
    @DisplayName("returnBook - 本人還書應成功（不拋例外）")
    void returnBook_success() {
        when(borrowRepository.returnBook(1L, 5L)).thenReturn(ResultCode.SUCCESS);

        assertThatCode(() -> borrowService.returnBook(1L, 5L))
                .doesNotThrowAnyException();
    }

    // ----------------------------------------------------------------
    // 測試 5：還書失敗 — 非本人借閱
    // 修正：改用 JUnit5 assertThrows 避免 AssertJ satisfies 干擾 Mockito
    // ----------------------------------------------------------------
    @Test
    @DisplayName("returnBook - 非本人借閱應拋出 BusinessException(-3)")
    void returnBook_notOwner() {
        when(borrowRepository.returnBook(2L, 5L)).thenReturn(ResultCode.NOT_OWNER);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> borrowService.returnBook(2L, 5L));
        assertThat(ex.getCode()).isEqualTo(ResultCode.NOT_OWNER);
    }
}
