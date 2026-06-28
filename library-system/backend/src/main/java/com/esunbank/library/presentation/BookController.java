package com.esunbank.library.presentation;

import com.esunbank.library.business.BookService;
import com.esunbank.library.presentation.dto.ApiResponse;
import com.esunbank.library.presentation.dto.BookDto;
import com.esunbank.library.presentation.dto.InventoryDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 展示層：書籍查詢 API（無需登入）。
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * GET /api/books
     * 回傳書籍清單，含每本書可借閱庫存數。
     */
    @GetMapping
    public ApiResponse<List<BookDto>> listBooks() {
        return ApiResponse.ok(bookService.listBooks());
    }

    /**
     * GET /api/books/{isbn}/inventory
     * 回傳指定 ISBN 的庫存明細與狀態。
     */
    @GetMapping("/{isbn}/inventory")
    public ApiResponse<List<InventoryDto>> listInventory(@PathVariable String isbn) {
        return ApiResponse.ok(bookService.listInventoryByIsbn(isbn));
    }
}
