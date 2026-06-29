package com.esunbank.library;

import com.esunbank.library.business.AuthService;
import com.esunbank.library.common.constant.ResultCode;
import com.esunbank.library.common.exception.BusinessException;
import com.esunbank.library.common.security.JwtUtil;
import com.esunbank.library.data.UserRepository;
import com.esunbank.library.presentation.dto.LoginResponse;
import com.esunbank.library.presentation.dto.RegisterResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthService 單元測試（Mockito Mock，不需要真實資料庫）。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil);
    }

    // ----------------------------------------------------------------
    // 測試 1：成功註冊
    // ----------------------------------------------------------------
    @Test
    @DisplayName("register - 手機未重複時應成功回傳 RegisterResponse")
    void register_success() {
        when(userRepository.registerUser(anyString(), anyString(), anyString()))
                .thenReturn(Map.of(
                        "p_result_code", ResultCode.SUCCESS,
                        "p_user_id",     1L
                ));

        RegisterResponse resp = authService.register("0912345678", "password123", "測試用戶");

        assertThat(resp.getUserId()).isEqualTo(1L);
        assertThat(resp.getUserName()).isEqualTo("測試用戶");
        verify(userRepository).registerUser(eq("0912345678"), anyString(), eq("測試用戶"));
    }

    // ----------------------------------------------------------------
    // 測試 2：手機重複應拋出 BusinessException（code -10）
    // 修正：Map.of() 不允許 null 值，改用 HashMap
    // ----------------------------------------------------------------
    @Test
    @DisplayName("register - 手機號碼重複時應拋出 BusinessException(-10)")
    void register_phoneExists() {
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("p_result_code", ResultCode.PHONE_EXISTS);
        mockResult.put("p_user_id", null);

        when(userRepository.registerUser(anyString(), anyString(), anyString()))
                .thenReturn(mockResult);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register("0912345678", "password123", "重複用戶"));

        assertThat(ex.getCode()).isEqualTo(ResultCode.PHONE_EXISTS);
        assertThat(ex.getMessage()).contains("手機號碼已被註冊");
    }

    // ----------------------------------------------------------------
    // 測試 3：密碼以 BCrypt 雜湊後存入（不存明碼）
    // ----------------------------------------------------------------
    @Test
    @DisplayName("register - 密碼應以 BCrypt 雜湊後傳入 Repository（不存明碼）")
    void register_passwordIsHashed() {
        String rawPassword = "mySecret123";

        when(userRepository.registerUser(anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    String hash = invocation.getArgument(1);
                    assertThat(hash).startsWith("$2a$");
                    assertThat(passwordEncoder.matches(rawPassword, hash)).isTrue();
                    return Map.of("p_result_code", ResultCode.SUCCESS, "p_user_id", 2L);
                });

        authService.register("0987654321", rawPassword, "雜湊測試");
    }

    // ----------------------------------------------------------------
    // 測試 4：登入成功
    // ----------------------------------------------------------------
    @Test
    @DisplayName("login - 正確手機+密碼時應回傳 LoginResponse 含 JWT")
    void login_success() {
        String rawPassword = "password123";
        String hash = passwordEncoder.encode(rawPassword);

        when(userRepository.getUserForLogin("0912345678"))
                .thenReturn(Map.of(
                        "user_id",       1L,
                        "password_hash", hash,
                        "user_name",     "測試用戶"
                ));
        when(jwtUtil.generateToken(1L, "測試用戶")).thenReturn("mock.jwt.token");

        LoginResponse resp = authService.login("0912345678", rawPassword);

        assertThat(resp.getToken()).isEqualTo("mock.jwt.token");
        assertThat(resp.getUserId()).isEqualTo(1L);
        assertThat(resp.getUserName()).isEqualTo("測試用戶");
    }

    // ----------------------------------------------------------------
    // 測試 5：密碼錯誤應拋出 BusinessException(401)
    // ----------------------------------------------------------------
    @Test
    @DisplayName("login - 密碼錯誤時應拋出 BusinessException(401)")
    void login_wrongPassword() {
        String hash = passwordEncoder.encode("correctPassword");

        when(userRepository.getUserForLogin("0912345678"))
                .thenReturn(Map.of(
                        "user_id",       1L,
                        "password_hash", hash,
                        "user_name",     "測試用戶"
                ));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login("0912345678", "wrongPassword"));
        assertThat(ex.getCode()).isEqualTo(401);
    }
}
