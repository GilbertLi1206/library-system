package com.esunbank.library.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 統一 API 回應格式。
 * 所有端點回傳此包裝類，前端以 code === 0 判斷成功。
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ApiResponse<T> {

    private int    code;
    private String message;
    private T      data;

    private ApiResponse() {}

    /** 成功（有資料） */
    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code    = 0;
        r.message = "成功";
        r.data    = data;
        return r;
    }

    /** 成功（無資料） */
    public static <T> ApiResponse<T> ok() {
        return ok(null);
    }

    /** 失敗 */
    public static <T> ApiResponse<T> fail(int code, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code    = code;
        r.message = message;
        r.data    = null;
        return r;
    }

    public int    getCode()    { return code; }
    public String getMessage() { return message; }
    public T      getData()    { return data; }
}
