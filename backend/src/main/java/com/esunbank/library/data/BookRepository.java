package com.esunbank.library.data;

import com.esunbank.library.presentation.dto.BookDto;
import com.esunbank.library.presentation.dto.InventoryDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 書籍與庫存資料存取層。
 * 以 CallableStatement 參數化呼叫 Stored Procedure，防止 SQL Injection。
 */
@Repository
public class BookRepository {

    private final JdbcTemplate jdbcTemplate;

    public BookRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    /** 呼叫 sp_list_books，回傳書籍清單（含可借閱數）。 */
    public List<BookDto> listBooks() {
        return jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement cs = conn.prepareCall("{call sp_list_books()}")) {
                List<BookDto> result = new ArrayList<>();
                boolean hasResult = cs.execute();
                if (!hasResult) return result;
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs != null && rs.next()) {
                        BookDto dto = new BookDto();
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setName(rs.getString("name"));
                        dto.setAuthor(rs.getString("author"));
                        dto.setIntroduction(rs.getString("introduction"));
                        dto.setAvailableCount(rs.getInt("available_count"));
                        result.add(dto);
                    }
                }
                return result;
            }
        });
    }

    /** 呼叫 sp_list_inventory_by_isbn，回傳某書庫存明細。 */
    public List<InventoryDto> listInventoryByIsbn(String isbn) {
        return jdbcTemplate.execute((Connection conn) -> {
            try (CallableStatement cs = conn.prepareCall("{call sp_list_inventory_by_isbn(?)}")) {
                cs.setString(1, isbn);
                List<InventoryDto> result = new ArrayList<>();
                boolean hasResult = cs.execute();
                if (!hasResult) return result;
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs != null && rs.next()) {
                        InventoryDto dto = new InventoryDto();
                        dto.setInventoryId(rs.getLong("inventory_id"));
                        dto.setIsbn(rs.getString("isbn"));
                        Timestamp ts = rs.getTimestamp("store_time");
                        if (ts != null) dto.setStoreTime(ts.toLocalDateTime());
                        dto.setStatus(rs.getString("status"));
                        result.add(dto);
                    }
                }
                return result;
            }
        });
    }
}
