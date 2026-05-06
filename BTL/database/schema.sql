-- MySQL 8.x — Quản lý phòng ban & nhân viên (BTL LTM)
CREATE DATABASE IF NOT EXISTS ltm_btl
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ltm_btl;

CREATE TABLE IF NOT EXISTS phong_ban (
    ma_pb   VARCHAR(20)  NOT NULL PRIMARY KEY,
    ten_pb  VARCHAR(200) NOT NULL,
    mo_ta   VARCHAR(500) DEFAULT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS nhan_vien (
    ma_nv     VARCHAR(20)  NOT NULL PRIMARY KEY,
    ten_nv    VARCHAR(200) NOT NULL,
    ngay_sinh DATE         NOT NULL,
    que_quan  VARCHAR(200) NOT NULL,
    ma_pb     VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_nv_pb FOREIGN KEY (ma_pb) REFERENCES phong_ban (ma_pb)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;
