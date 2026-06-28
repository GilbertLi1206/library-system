package com.esunbank.library.common.enums;

/**
 * 庫存狀態列舉，對應資料庫 inventory.status 欄位。
 */
public enum InventoryStatus {
    在庫,
    出借中,
    整理中,
    遺失,
    損毀,
    廢棄;

    /** 只有「在庫」狀態可借閱 */
    public boolean isBorrowable() {
        return this == 在庫;
    }
}
