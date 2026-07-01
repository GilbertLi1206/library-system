package com.esunbank.library.data;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

/**
 * 使用者資料存取層。
 * 所有 DB 操作一律透過 Stored Procedure，以 CallableStatement 參數化防止 SQL Injection。
 */
@Repository
public class UserRepository {

    private final JdbcTemplate   jdbcTemplate;
    private final SimpleJdbcCall callRegister;
    private final SimpleJdbcCall callUpdateLogin;

    public UserRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);

        this.callRegister = new SimpleJdbcCall(jdbcTemplate)
                .withoutProcedureColumnMetaDataAccess()
                .withProcedureName("sp_register_user")
                .declareParameters(
                        new SqlParameter("p_phone",         Types.VARCHAR),
                        new SqlParameter("p_password_hash", Types.VARCHAR),
                        new SqlParameter("p_user_name",     Types.VARCHAR),
                        new SqlOutParameter("p_user_id",     Types.BIGINT),
                        new SqlOutParameter("p_result_code", Types.INTEGER)
                );

        this.callUpdateLogin = new SimpleJdbcCall(jdbcTemplate)
                .withoutProcedureColumnMetaDataAccess()
                .withProcedureName("sp_update_last_login")
                .declareParameters(
                        new SqlParameter("p_user_id", Types.BIGINT)
                );
    }

    /**
     * 呼叫 sp_register_user。
     * @return OUT 參數 Map，含 p_user_id 與 p_result_code
     */
    public Map<String, Object> registerUser(String phone, String passwordHash, String userName) {
        return callRegister.execute(Map.of(
                "p_phone",         phone,
                "p_password_hash", passwordHash,
                "p_user_name",     userName
        ));
    }

    /**
     * 呼叫 sp_get_user_for_login。
     * 以 CallableStatement 直接讀取結果集，回傳 user_id、password_hash、user_name。
     * 查無則回傳 null。
     */
    public Map<String, Object> getUserForLogin(String phone) {
        return jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement cs = conn.prepareCall("{call sp_get_user_for_login(?)}")) {
                cs.setString(1, phone);
                boolean hasResult = cs.execute();
                if (!hasResult) return null;
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs == null || !rs.next()) return null;
                    Map<String, Object> row = new HashMap<>();
                    row.put("user_id",       rs.getLong("user_id"));
                    row.put("password_hash", rs.getString("password_hash"));
                    row.put("user_name",     rs.getString("user_name"));
                    return row;
                }
            }
        });
    }

    /** 呼叫 sp_update_last_login */
    public void updateLastLogin(Long userId) {
        callUpdateLogin.execute(Map.of("p_user_id", userId));
    }
}
