package com.ltm.btl.dao;

import com.ltm.btl.db.DataSource;
import com.ltm.btl.model.NhanVien;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NhanVienDao {
    private final DataSource dataSource;

    public NhanVienDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static NhanVien map(ResultSet rs) throws SQLException {
        Date d = rs.getDate("ngay_sinh");
        LocalDate ns = d != null ? d.toLocalDate() : null;
        return new NhanVien(
                rs.getString("ma_nv"),
                rs.getString("ten_nv"),
                ns,
                rs.getString("que_quan"),
                rs.getString("ma_pb")
        );
    }

    public List<NhanVien> findAll() throws SQLException {
        String sql = "SELECT ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb FROM nhan_vien ORDER BY ma_nv";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<NhanVien> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<NhanVien> findByPhongBan(String maPb) throws SQLException {
        String sql = "SELECT ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb FROM nhan_vien WHERE ma_pb = ? ORDER BY ma_nv";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPb);
            try (ResultSet rs = ps.executeQuery()) {
                List<NhanVien> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<NhanVien> findByQueQuan(String queQuanLike) throws SQLException {
        String sql = "SELECT ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb FROM nhan_vien WHERE que_quan LIKE ? ORDER BY ma_nv";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + queQuanLike + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<NhanVien> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public Optional<NhanVien> findByMa(String maNv) throws SQLException {
        String sql = "SELECT ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb FROM nhan_vien WHERE ma_nv = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNv);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(rs));
            }
        }
    }

    public int insert(NhanVien nv) throws SQLException {
        String sql = "INSERT INTO nhan_vien (ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb) VALUES (?,?,?,?,?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv.maNv());
            ps.setString(2, nv.tenNv());
            ps.setDate(3, Date.valueOf(nv.ngaySinh()));
            ps.setString(4, nv.queQuan());
            ps.setString(5, nv.maPb());
            return ps.executeUpdate();
        }
    }

    public int update(NhanVien nv) throws SQLException {
        String sql = "UPDATE nhan_vien SET ten_nv = ?, ngay_sinh = ?, que_quan = ?, ma_pb = ? WHERE ma_nv = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nv.tenNv());
            ps.setDate(2, Date.valueOf(nv.ngaySinh()));
            ps.setString(3, nv.queQuan());
            ps.setString(4, nv.maPb());
            ps.setString(5, nv.maNv());
            return ps.executeUpdate();
        }
    }

    public boolean deleteByMa(String maNv) throws SQLException {
        String sql = "DELETE FROM nhan_vien WHERE ma_nv = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNv);
            return ps.executeUpdate() > 0;
        }
    }
}
