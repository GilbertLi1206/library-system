package com.esunbank.library.presentation.dto;

import java.time.LocalDateTime;

/** 庫存明細 DTO */
public class InventoryDto {

    private Long          inventoryId;
    private String        isbn;
    private LocalDateTime storeTime;
    private String        status;

    public InventoryDto() {}

    public Long          getInventoryId() { return inventoryId; }
    public void          setInventoryId(Long inventoryId) { this.inventoryId = inventoryId; }
    public String        getIsbn()        { return isbn; }
    public void          setIsbn(String isbn) { this.isbn = isbn; }
    public LocalDateTime getStoreTime()   { return storeTime; }
    public void          setStoreTime(LocalDateTime storeTime) { this.storeTime = storeTime; }
    public String        getStatus()      { return status; }
    public void          setStatus(String status) { this.status = status; }
}
