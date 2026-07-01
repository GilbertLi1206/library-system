-- ============================================================
-- 02_stored_procedures.sql
-- 線上圖書借閱系統 — Stored Procedures
-- MySQL 8.0
-- ============================================================

USE library_db;

-- 每次重建前先 DROP（方便重跑）
DROP PROCEDURE IF EXISTS sp_register_user;
DROP PROCEDURE IF EXISTS sp_get_user_for_login;
DROP PROCEDURE IF EXISTS sp_update_last_login;
DROP PROCEDURE IF EXISTS sp_list_books;
DROP PROCEDURE IF EXISTS sp_list_inventory_by_isbn;
DROP PROCEDURE IF EXISTS sp_borrow_book;
DROP PROCEDURE IF EXISTS sp_return_book;
DROP PROCEDURE IF EXISTS sp_list_user_records;

DELIMITER //

-- ============================================================
-- SP 1：sp_register_user
-- 目的：直接嘗試 INSERT；若手機重複（SQLSTATE '23000'），回 -10。
--       以 INSERT+HANDLER 取代 SELECT+INSERT，避免並行競態。
-- 輸入：p_phone, p_password_hash, p_user_name
-- 輸出：p_user_id (新使用者 ID), p_result_code (0=成功, -10=手機重複, -99=系統錯誤)
-- ============================================================
CREATE PROCEDURE sp_register_user(
    IN  p_phone         VARCHAR(20),
    IN  p_password_hash VARCHAR(100),
    IN  p_user_name     VARCHAR(50),
    OUT p_user_id       BIGINT,
    OUT p_result_code   INT
)
BEGIN
    -- SQLSTATE '23000' = integrity constraint violation（含 duplicate key）
    DECLARE EXIT HANDLER FOR SQLSTATE '23000'
    BEGIN
        ROLLBACK;
        SET p_result_code = -10;   -- 手機號碼重複
        SET p_user_id     = NULL;
    END;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result_code = -99;   -- 系統錯誤
        SET p_user_id     = NULL;
    END;

    START TRANSACTION;

    INSERT INTO `user` (phone_number, password_hash, user_name, registration_time)
    VALUES (p_phone, p_password_hash, p_user_name, NOW());

    SET p_user_id     = LAST_INSERT_ID();
    SET p_result_code = 0;         -- 成功
    COMMIT;
END //

-- ============================================================
-- SP 2：sp_get_user_for_login
-- 目的：依手機號碼查詢使用者（供後端比對密碼）。
-- 輸入：p_phone
-- 輸出：Result Set（user_id, password_hash, user_name）
-- ============================================================
CREATE PROCEDURE sp_get_user_for_login(
    IN p_phone VARCHAR(20)
)
BEGIN
    SELECT user_id,
           password_hash,
           user_name
    FROM `user`
    WHERE phone_number = p_phone
    LIMIT 1;
END //

-- ============================================================
-- SP 3：sp_update_last_login
-- 目的：更新最後登入時間。
-- 輸入：p_user_id
-- ============================================================
CREATE PROCEDURE sp_update_last_login(
    IN p_user_id BIGINT
)
BEGIN
    UPDATE `user`
    SET last_login_time = NOW()
    WHERE user_id = p_user_id;
END //

-- ============================================================
-- SP 4：sp_list_books
-- 目的：回傳書籍清單，附每本書「可借閱庫存數」（狀態='在庫' 的數量）。
-- 輸出：Result Set（isbn, name, author, introduction, available_count）
-- ============================================================
CREATE PROCEDURE sp_list_books()
BEGIN
    SELECT
        b.isbn,
        b.name,
        b.author,
        b.introduction,
        COUNT(CASE WHEN i.status = '在庫' THEN 1 END) AS available_count
    FROM book b
    LEFT JOIN inventory i ON b.isbn = i.isbn
    GROUP BY b.isbn, b.name, b.author, b.introduction
    ORDER BY b.name;
END //

-- ============================================================
-- SP 5：sp_list_inventory_by_isbn
-- 目的：回傳某 ISBN 的庫存明細與狀態。
-- 輸入：p_isbn
-- 輸出：Result Set（inventory_id, isbn, store_time, status）
-- ============================================================
CREATE PROCEDURE sp_list_inventory_by_isbn(
    IN p_isbn VARCHAR(20)
)
BEGIN
    SELECT inventory_id,
           isbn,
           store_time,
           status
    FROM inventory
    WHERE isbn = p_isbn
    ORDER BY inventory_id;
END //

-- ============================================================
-- SP 6：sp_borrow_book
-- 目的：借書。交易內以 FOR UPDATE 防止並行；更新庫存狀態並新增借閱紀錄。
-- 輸入：p_user_id, p_inventory_id
-- 輸出：p_result_code (0=成功, -1=查無此庫存, -2=非可借閱狀態, -99=系統錯誤)
-- ============================================================
CREATE PROCEDURE sp_borrow_book(
    IN  p_user_id      BIGINT,
    IN  p_inventory_id BIGINT,
    OUT p_result_code  INT
)
BEGIN
    DECLARE v_status VARCHAR(10) DEFAULT NULL;

    -- 任一 SQL 例外則整筆交易回滾
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result_code = -99;
    END;

    START TRANSACTION;

    -- 以排他鎖取得庫存狀態，防止並行重複借閱
    SELECT status INTO v_status
    FROM inventory
    WHERE inventory_id = p_inventory_id
    FOR UPDATE;

    IF v_status IS NULL THEN
        -- 查無此庫存
        SET p_result_code = -1;
        ROLLBACK;
    ELSEIF v_status <> '在庫' THEN
        -- 非可借閱狀態（已出借、整理中等）
        SET p_result_code = -2;
        ROLLBACK;
    ELSE
        -- 更新庫存狀態為「出借中」
        UPDATE inventory
        SET status = '出借中'
        WHERE inventory_id = p_inventory_id;

        -- 新增借閱紀錄
        INSERT INTO borrowing_record (user_id, inventory_id, borrowing_time)
        VALUES (p_user_id, p_inventory_id, NOW());

        SET p_result_code = 0;   -- 成功
        COMMIT;
    END IF;
END //

-- ============================================================
-- SP 7：sp_return_book
-- 目的：還書。交易內驗證借閱人身份，更新庫存狀態並記錄歸還時間。
-- 輸入：p_user_id, p_inventory_id
-- 輸出：p_result_code (0=成功, -1=查無進行中借閱, -3=非本人借閱, -99=系統錯誤)
-- ============================================================
CREATE PROCEDURE sp_return_book(
    IN  p_user_id      BIGINT,
    IN  p_inventory_id BIGINT,
    OUT p_result_code  INT
)
BEGIN
    DECLARE v_record_id     BIGINT  DEFAULT NULL;
    DECLARE v_borrower_id   BIGINT  DEFAULT NULL;
    DECLARE v_inv_status    VARCHAR(10) DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result_code = -99;
    END;

    START TRANSACTION;

    -- 以排他鎖取得庫存狀態
    SELECT status INTO v_inv_status
    FROM inventory
    WHERE inventory_id = p_inventory_id
    FOR UPDATE;

    -- 查詢對應的未歸還借閱紀錄（亦加鎖）
    SELECT record_id, user_id INTO v_record_id, v_borrower_id
    FROM borrowing_record
    WHERE inventory_id = p_inventory_id
      AND return_time IS NULL
    ORDER BY borrowing_time DESC
    LIMIT 1
    FOR UPDATE;

    IF v_record_id IS NULL THEN
        -- 查無進行中的借閱紀錄
        SET p_result_code = -1;
        ROLLBACK;
    ELSEIF v_borrower_id <> p_user_id THEN
        -- 不是本人借的書，拒絕還書
        SET p_result_code = -3;
        ROLLBACK;
    ELSE
        -- 更新庫存狀態回「在庫」
        UPDATE inventory
        SET status = '在庫'
        WHERE inventory_id = p_inventory_id;

        -- 更新借閱紀錄的歸還時間
        UPDATE borrowing_record
        SET return_time = NOW()
        WHERE record_id = v_record_id;

        SET p_result_code = 0;   -- 成功
        COMMIT;
    END IF;
END //

-- ============================================================
-- SP 8：sp_list_user_records
-- 目的：回傳指定使用者的借閱紀錄（含書名、借出/歸還時間、是否已歸還）。
-- 輸入：p_user_id
-- 輸出：Result Set
-- ============================================================
CREATE PROCEDURE sp_list_user_records(
    IN p_user_id BIGINT
)
BEGIN
    SELECT
        br.record_id,
        br.inventory_id,
        b.isbn,
        b.name        AS book_name,
        b.author,
        br.borrowing_time,
        br.return_time,
        CASE WHEN br.return_time IS NULL THEN 0 ELSE 1 END AS is_returned
    FROM borrowing_record br
    INNER JOIN inventory  i ON br.inventory_id = i.inventory_id
    INNER JOIN book       b ON i.isbn = b.isbn
    WHERE br.user_id = p_user_id
    ORDER BY br.borrowing_time DESC;
END //

DELIMITER ;
