package com.esunbank.library.presentation;

import com.esunbank.library.business.BorrowService;
import com.esunbank.library.presentation.dto.ApiResponse;
import com.esunbank.library.presentation.dto.BorrowRequest;
import com.esunbank.library.presentation.dto.BorrowingRecordDto;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 展示層：借還書與借閱紀錄 API（需 JWT 驗證）。
 *
 * 重要安全原則：user_id 一律從 JWT（SecurityContext Authentication.getPrincipal()）取得，
 * 禁止從 request body 讀取，防止前端偽造 user_id 造成越權。
 */
@RestController
@RequestMapping("/api")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    /**
     * POST /api/borrow
     * 借書：user_id 取自 JWT，inventoryId 由 body 傳入。
     */
    @PostMapping("/borrow")
    public ApiResponse<Void> borrowBook(@Valid @RequestBody BorrowRequest request,
                                        Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        borrowService.borrowBook(userId, request.getInventoryId());
        return ApiResponse.ok();
    }

    /**
     * POST /api/return
     * 還書：user_id 取自 JWT，僅能還自己借的書。
     */
    @PostMapping("/return")
    public ApiResponse<Void> returnBook(@Valid @RequestBody BorrowRequest request,
                                        Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        borrowService.returnBook(userId, request.getInventoryId());
        return ApiResponse.ok();
    }

    /**
     * GET /api/records
     * 取得當前登入者的所有借閱紀錄。
     */
    @GetMapping("/records")
    public ApiResponse<List<BorrowingRecordDto>> getRecords(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.ok(borrowService.listUserRecords(userId));
    }
}
