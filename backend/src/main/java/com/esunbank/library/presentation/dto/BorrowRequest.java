package com.esunbank.library.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** 借書 / 還書請求 DTO（共用） */
public class BorrowRequest {

    @NotNull(message = "庫存 ID 不得為空")
    @Positive(message = "庫存 ID 必須為正整數")
    private Long inventoryId;

    public Long getInventoryId() { return inventoryId; }
    public void setInventoryId(Long inventoryId) { this.inventoryId = inventoryId; }
}
