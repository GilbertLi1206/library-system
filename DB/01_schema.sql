-- ============================================================
-- 01_schema.sql
-- 線上圖書借閱系統 — 資料庫綱要 (DDL)
-- MySQL 8.0 / InnoDB
-- ============================================================
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- ------------------------------------------------------------
-- 1. user（使用者）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    user_id           BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '使用者 ID，主鍵',
    phone_number      VARCHAR(20)   NOT NULL                 COMMENT '手機號碼，唯一，作為登入帳號',
    password_hash     VARCHAR(100)  NOT NULL                 COMMENT 'BCrypt 雜湊結果（已含 salt）',
    user_name         VARCHAR(50)   NOT NULL                 COMMENT '使用者名稱',
    registration_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '註冊時間',
    last_login_time   DATETIME      NULL                     COMMENT '最後登入時間',
    PRIMARY KEY (user_id),
    UNIQUE  KEY uk_phone_number (phone_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者';

-- ------------------------------------------------------------
-- 2. book（書籍）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS book (
    isbn          VARCHAR(20)  NOT NULL  COMMENT '國際標準書號，主鍵',
    name          VARCHAR(200) NOT NULL  COMMENT '書名',
    author        VARCHAR(100) NULL      COMMENT '作者',
    introduction  TEXT         NULL      COMMENT '書籍簡介',
    PRIMARY KEY (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='書籍';

-- ------------------------------------------------------------
-- 3. inventory（庫存）
-- status 允許值：在庫 / 出借中 / 整理中 / 遺失 / 損毀 / 廢棄
--   可借閱 = 在庫；已借閱 = 出借中
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id  BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '庫存 ID，主鍵',
    isbn          VARCHAR(20)  NOT NULL                 COMMENT '對應書籍 ISBN',
    store_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入庫時間',
    status        VARCHAR(10)  NOT NULL DEFAULT '在庫'  COMMENT '書籍狀態',
    PRIMARY KEY (inventory_id),
    INDEX idx_inventory_isbn (isbn),
    CONSTRAINT fk_inventory_book FOREIGN KEY (isbn) REFERENCES book(isbn)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='庫存';

-- ------------------------------------------------------------
-- 4. borrowing_record（借閱紀錄）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS borrowing_record (
    record_id      BIGINT    NOT NULL AUTO_INCREMENT  COMMENT '紀錄 ID，主鍵',
    user_id        BIGINT    NOT NULL                 COMMENT '使用者 ID',
    inventory_id   BIGINT    NOT NULL                 COMMENT '庫存 ID',
    borrowing_time DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出時間',
    return_time    DATETIME  NULL                     COMMENT '歸還時間（未還為 NULL）',
    PRIMARY KEY (record_id),
    INDEX idx_br_user      (user_id),         -- 題目要求索引 1
    INDEX idx_br_inventory (inventory_id),    -- 題目要求索引 2
    CONSTRAINT fk_br_user      FOREIGN KEY (user_id)      REFERENCES `user`(user_id),
    CONSTRAINT fk_br_inventory FOREIGN KEY (inventory_id) REFERENCES inventory(inventory_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借閱紀錄';
