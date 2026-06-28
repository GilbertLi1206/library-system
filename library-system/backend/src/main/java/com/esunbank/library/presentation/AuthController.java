package com.esunbank.library.presentation;

import com.esunbank.library.business.AuthService;
import com.esunbank.library.presentation.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 展示層：身份驗證相關 API。
 * 僅做參數驗證與 DTO 組裝，商業邏輯委由 AuthService 處理。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/register
     * 使用者以手機號碼、密碼、姓名進行註冊。
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse data = authService.register(
                request.getPhoneNumber(),
                request.getPassword(),
                request.getUserName()
        );
        return ApiResponse.ok(data);
    }

    /**
     * POST /api/auth/login
     * 登入成功回傳 JWT Token 與使用者基本資訊。
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse data = authService.login(
                request.getPhoneNumber(),
                request.getPassword()
        );
        return ApiResponse.ok(data);
    }
}
