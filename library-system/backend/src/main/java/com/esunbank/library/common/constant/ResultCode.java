package com.esunbank.library.common.constant;

/**
 * Stored Procedure 回傳結果碼定義。
 * 對應 DB 層所有 SP 的 OUT p_result_code。
 */
public final class ResultCode {

    private ResultCode() {}

    /** 成功 */
    public static final int SUCCESS       =   0;
    /** 查無資料（查無庫存 / 查無進行中借閱） */
    public static final int NOT_FOUND     =  -1;
    /** 狀態不符（庫存非「在庫」） */
    public static final int WRONG_STATUS  =  -2;
    /** 非本人借閱，拒絕還書 */
    public static final int NOT_OWNER     =  -3;
    /** 手機號碼已被註冊 */
    public static final int PHONE_EXISTS  = -10;
    /** 系統錯誤（SQL Exception 等） */
    public static final int SYSTEM_ERROR  = -99;
}
