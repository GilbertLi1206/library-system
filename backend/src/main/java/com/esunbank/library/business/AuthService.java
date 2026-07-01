package com.esunbank.library.business;

import com.esunbank.library.common.constant.ResultCode;
import com.esunbank.library.common.exception.BusinessException;
import com.esunbank.library.common.security.JwtUtil;
import com.esunbank.library.data.UserRepository;
import com.esunbank.library.presentation.dto.LoginResponse;
import com.esunbank.library.presentation.dto.RegisterResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 身份驗證業務層：處理註冊、登入流程。
 *
 * 密碼安全：以 BCryptPasswordEncoder 雜湊後再存入 DB（BCrypt 自動含 salt）。
 * 登入時以 matches() 比對，DB 中從不存明碼。
 *
 * 交易邊界：真正的交易在 sp_register_user SP 內部；
 * @Transactional 此處作防禦縱深（若 Service 呼叫多個 Repository 時確保一致性）。
 */
@Service
public class AuthService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil         jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil         = jwtUtil;
    }

    /**
     * 使用者註冊。
     * SP 內部已含手機重複檢查與 Transaction。
     */
    @Transactional
    public RegisterResponse register(String phoneNumber, String rawPassword, String userName) {
        // BCrypt 雜湊（自動含 salt，每次產生不同 hash）
        String hash = passwordEncoder.encode(rawPassword);

        Map<String, Object> out = userRepository.registerUser(phoneNumber, hash, userName);
        int resultCode = ((Number) out.get("p_result_code")).intValue();

        switch (resultCode) {
            case ResultCode.SUCCESS -> {
                Long userId = ((Number) out.get("p_user_id")).longValue();
                return new RegisterResponse(userId, userName);
            }
            case ResultCode.PHONE_EXISTS ->
                throw new BusinessException(ResultCode.PHONE_EXISTS, "此手機號碼已被註冊");
            default ->
                throw new BusinessException(ResultCode.SYSTEM_ERROR, "系統錯誤，請稍後再試");
        }
    }

    /**
     * 使用者登入：查詢使用者 → BCrypt 比對 → 產生 JWT → 更新登入時間。
     */
    public LoginResponse login(String phoneNumber, String rawPassword) {
        Map<String, Object> userRow = userRepository.getUserForLogin(phoneNumber);
        if (userRow == null) {
            throw new BusinessException(401, "手機號碼或密碼錯誤");
        }

        String storedHash = (String) userRow.get("password_hash");
        // BCrypt matches()：比對明碼與雜湊，不還原明碼
        if (!passwordEncoder.matches(rawPassword, storedHash)) {
            throw new BusinessException(401, "手機號碼或密碼錯誤");
        }

        Long   userId   = ((Number) userRow.get("user_id")).longValue();
        String userName = (String)  userRow.get("user_name");

        // 非同步更新最後登入時間（失敗不影響登入結果）
        try {
            userRepository.updateLastLogin(userId);
        } catch (Exception e) {
            // 記錄但不拋出：登入時間更新失敗不應阻擋登入
        }

        String token = jwtUtil.generateToken(userId, userName);
        return new LoginResponse(token, userId, userName);
    }
}
