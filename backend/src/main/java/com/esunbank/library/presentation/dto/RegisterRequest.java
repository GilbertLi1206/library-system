package com.esunbank.library.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 註冊請求 DTO */
public class RegisterRequest {

    @NotBlank(message = "手機號碼不得為空")
    @Pattern(regexp = "^09\\d{8}$", message = "手機號碼格式不正確（例：0912345678）")
    private String phoneNumber;

    @NotBlank(message = "密碼不得為空")
    @Size(min = 8, max = 64, message = "密碼長度須介於 8 至 64 個字元")
    private String password;

    @NotBlank(message = "使用者名稱不得為空")
    @Size(max = 50, message = "使用者名稱不得超過 50 個字元")
    private String userName;

    public String getPhoneNumber() { return phoneNumber; }
    public void   setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPassword()    { return password; }
    public void   setPassword(String password)       { this.password = password; }
    public String getUserName()    { return userName; }
    public void   setUserName(String userName)       { this.userName = userName; }
}
