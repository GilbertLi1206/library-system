package com.esunbank.library.presentation.dto;

import jakarta.validation.constraints.NotBlank;

/** 登入請求 DTO */
public class LoginRequest {

    @NotBlank(message = "手機號碼不得為空")
    private String phoneNumber;

    @NotBlank(message = "密碼不得為空")
    private String password;

    public String getPhoneNumber() { return phoneNumber; }
    public void   setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPassword()    { return password; }
    public void   setPassword(String password)       { this.password = password; }
}
