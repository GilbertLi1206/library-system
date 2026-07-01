package com.esunbank.library.presentation.dto;

/** 登入成功回應 DTO */
public class LoginResponse {

    private String token;
    private Long   userId;
    private String userName;

    public LoginResponse(String token, Long userId, String userName) {
        this.token    = token;
        this.userId   = userId;
        this.userName = userName;
    }

    public String getToken()    { return token; }
    public Long   getUserId()   { return userId; }
    public String getUserName() { return userName; }
}
