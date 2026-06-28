package com.esunbank.library.presentation.dto;

import java.time.LocalDateTime;

/** 借閱紀錄 DTO */
public class BorrowingRecordDto {

    private Long          recordId;
    private Long          inventoryId;
    private String        isbn;
    private String        bookName;
    private String        author;
    private LocalDateTime borrowingTime;
    private LocalDateTime returnTime;
    private boolean       isReturned;

    public BorrowingRecordDto() {}

    public Long          getRecordId()     { return recordId; }
    public void          setRecordId(Long recordId) { this.recordId = recordId; }
    public Long          getInventoryId()  { return inventoryId; }
    public void          setInventoryId(Long inventoryId) { this.inventoryId = inventoryId; }
    public String        getIsbn()         { return isbn; }
    public void          setIsbn(String isbn) { this.isbn = isbn; }
    public String        getBookName()     { return bookName; }
    public void          setBookName(String bookName) { this.bookName = bookName; }
    public String        getAuthor()       { return author; }
    public void          setAuthor(String author) { this.author = author; }
    public LocalDateTime getBorrowingTime(){ return borrowingTime; }
    public void          setBorrowingTime(LocalDateTime borrowingTime) { this.borrowingTime = borrowingTime; }
    public LocalDateTime getReturnTime()   { return returnTime; }
    public void          setReturnTime(LocalDateTime returnTime) { this.returnTime = returnTime; }
    public boolean       isReturned()      { return isReturned; }
    public void          setReturned(boolean returned) { isReturned = returned; }
}
