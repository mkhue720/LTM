package com.ltm.btl.model;

import java.time.LocalDate;

public record NhanVien(String maNv, String tenNv, LocalDate ngaySinh, String queQuan, String maPb) {
}
