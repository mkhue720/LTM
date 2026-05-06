package com.ltm.btl.dao;

import com.ltm.btl.db.DataSource;
import com.ltm.btl.model.PhongBan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PhongBanDao {
    private final DataSource dataSource;

    public PhongBanDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<PhongBan> findAll() throws SQLException {
        String sql = "SELECT ma_pb, ten_pb, mo_ta FROM phong_ban ORDER BY ma_pb";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<PhongBan> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new PhongBan(
                        rs.getString("ma_pb"),
                        rs.getString("ten_pb"),
                        rs.getString("mo_ta")
                ));
            }
            return list;
        }
    }

    public Optional<PhongBan> findByMa(String maPb) throws SQLException {
        String sql = "SELECT ma_pb, ten_pb, mo_ta FROM phong_ban WHERE ma_pb = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPb);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new PhongBan(
                        rs.getString("ma_pb"),
                        rs.getString("ten_pb"),
                        rs.getString("mo_ta")
                ));
            }
        }
    }

    public int insert(PhongBan pb) throws SQLException {
        String sql = "INSERT INTO phong_ban (ma_pb, ten_pb, mo_ta) VALUES (?,?,?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pb.maPb());
            ps.setString(2, pb.tenPb());
            ps.setString(3, pb.moTa());
            return ps.executeUpdate();
        }
    }

    public int update(PhongBan pb) throws SQLException {
        String sql = "UPDATE phong_ban SET ten_pb = ?, mo_ta = ? WHERE ma_pb = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pb.tenPb());
            ps.setString(2, pb.moTa());
            ps.setString(3, pb.maPb());
            return ps.executeUpdate();
        }
    }

    /**
     * Xóa phòng ban. Thất bại nếu còn nhân viên thuộc phòng (FK RESTRICT).
     */
    public boolean deleteByMa(String maPb) throws SQLException {
        String sql = "DELETE FROM phong_ban WHERE ma_pb = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPb);
            return ps.executeUpdate() > 0;
        }
    }

    public int countNhanVienByPhong(String maPb) throws SQLException {
        String sql = "SELECT COUNT(*) FROM nhan_vien WHERE ma_pb = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPb);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
