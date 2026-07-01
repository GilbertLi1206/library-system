package com.esunbank.library.presentation.dto;

/** 註冊成功回應 DTO */
public class RegisterResponse {

    private Long   userId;
    private String userName;

    public RegisterResponse(Long userId, String userName) {
        this.userId   = userId;
        this.userName = userName;
    }

    public Long   getUserId()   { return userId; }
    public String getUserName() { return userName; }
}
