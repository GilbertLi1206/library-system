package com.esunbank.library.data;

import com.esunbank.library.presentation.dto.BorrowingRecordDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 借還書資料存取層。
 * sp_borrow_book 與 sp_return_book 的交易控制在 SP 內部（START TRANSACTION / COMMIT / ROLLBACK）。
 * user_id 一律由呼叫端（Service）從 JWT 取得後傳入，不從前端 request body 讀取。
 */
@Repository
public class BorrowRepository {

    private final JdbcTemplate   jdbcTemplate;
    private final SimpleJdbcCall callBorrow;
    private final SimpleJdbcCall callReturn;

    public BorrowRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);

        this.callBorrow = new SimpleJdbcCall(jdbcTemplate)
                .withoutProcedureColumnMetaDataAccess()
                .withProcedureName("sp_borrow_book")
                .declareParameters(
                        new SqlParameter("p_user_id",      Types.BIGINT),
                        new SqlParameter("p_inventory_id", Types.BIGINT),
                        new SqlOutParameter("p_result_code", Types.INTEGER)
                );

        this.callReturn = new SimpleJdbcCall(jdbcTemplate)
                .withoutProcedureColumnMetaDataAccess()
                .withProcedureName("sp_return_book")
                .declareParameters(
                        new SqlParameter("p_user_id",      Types.BIGINT),
                        new SqlParameter("p_inventory_id", Types.BIGINT),
                        new SqlOutParameter("p_result_code", Types.INTEGER)
                );
    }

    /**
     * 呼叫 sp_borrow_book。
     * @return result_code（0=成功, -1=查無庫存, -2=非可借閱狀態, -99=系統錯誤）
     */
    public int borrowBook(Long userId, Long inventoryId) {
        Map<String, Object> out = callBorrow.execute(Map.of(
                "p_user_id",      userId,
                "p_inventory_id", inventoryId
        ));
        return ((Number) out.get("p_result_code")).intValue();
    }

    /**
     * 呼叫 sp_return_book。
     * @return result_code（0=成功, -1=查無進行中借閱, -3=非本人借閱, -99=系統錯誤）
     */
    public int returnBook(Long userId, Long inventoryId) {
        Map<String, Object> out = callReturn.execute(Map.of(
                "p_user_id",      userId,
                "p_inventory_id", inventoryId
        ));
        return ((Number) out.get("p_result_code")).intValue();
    }

    /**
     * 呼叫 sp_list_user_records，回傳使用者借閱紀錄。
     */
    public List<BorrowingRecordDto> listUserRecords(Long userId) {
        return jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement cs = conn.prepareCall("{call sp_list_user_records(?)}")) {
                cs.setLong(1, userId);
                List<BorrowingRecordDto> result = new ArrayList<>();
                boolean hasResult = cs.execute();
                if (!hasResult) return result;
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs != null && rs.next()) {
                        BorrowingRecordDto dto = new BorrowingRecordDto();
                        dto.setRecordId(rs.getLong("record_id"));
                        dto.setInventoryId(rs.getLong("inventory_id"));
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setBookName(rs.getString("book_name"));
                        dto.setAuthor(rs.getString("author"));
                        Timestamp bt = rs.getTimestamp("borrowing_time");
                        if (bt != null) dto.setBorrowingTime(bt.toLocalDateTime());
                        Timestamp rt = rs.getTimestamp("return_time");
                        if (rt != null) dto.setReturnTime(rt.toLocalDateTime());
                        dto.setReturned(rs.getInt("is_returned") == 1);
                        result.add(dto);
                    }
                }
                return result;
            }
        });
    }
}
