package com.esunbank.library.business;

import com.esunbank.library.data.BookRepository;
import com.esunbank.library.presentation.dto.BookDto;
import com.esunbank.library.presentation.dto.InventoryDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 書籍業務層：書籍清單查詢、庫存明細查詢。
 * 為唯讀操作，不涉及交易。
 */
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /** 取得所有書籍清單（含每本書可借閱庫存數）。 */
    public List<BookDto> listBooks() {
        return bookRepository.listBooks();
    }

    /** 取得某 ISBN 的庫存明細。 */
    public List<InventoryDto> listInventoryByIsbn(String isbn) {
        return bookRepository.listInventoryByIsbn(isbn);
    }
}
