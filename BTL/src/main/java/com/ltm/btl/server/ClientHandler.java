package com.ltm.btl.server;

import com.ltm.btl.dao.NhanVienDao;
import com.ltm.btl.dao.PhongBanDao;
import com.ltm.btl.model.NhanVien;
import com.ltm.btl.model.PhongBan;
import com.ltm.btl.protocol.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final PhongBanDao phongBanDao;
    private final NhanVienDao nhanVienDao;

    public ClientHandler(Socket socket, PhongBanDao phongBanDao, NhanVienDao nhanVienDao) {
        this.socket = socket;
        this.phongBanDao = phongBanDao;
        this.nhanVienDao = nhanVienDao;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {
            String line;
            while ((line = in.readLine()) != null) {
                String response = handle(line.trim());
                out.write(Protocol.lineBytes(response));
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("Ket noi dong: " + e.getMessage());
        }
    }

    String handle(String line) {
        if (line.isEmpty()) {
            return Protocol.err("Lenh rong");
        }
        String[] p = Protocol.splitCommand(line);
        String cmd = p[0];
        try {
            return switch (cmd) {
                case Protocol.CMD_PING -> Protocol.ok("PONG");
                case Protocol.CMD_LIST_PB -> handleListPb();
                case Protocol.CMD_LIST_NV -> handleListNv();
                case Protocol.CMD_ADD_PB -> handleAddPb(p);
                case Protocol.CMD_UPD_PB -> handleUpdPb(p);
                case Protocol.CMD_DEL_PB -> handleDelPb(p);
                case Protocol.CMD_LIST_NV_PB -> handleListNvPb(p);
                case Protocol.CMD_LIST_NV_QQ -> handleListNvQq(p);
                case Protocol.CMD_ADD_NV -> handleAddNv(p);
                case Protocol.CMD_UPD_NV -> handleUpdNv(p);
                case Protocol.CMD_DEL_NV -> handleDelNv(p);
                default -> Protocol.err("Khong biet lenh: " + cmd);
            };
        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException) {
                return Protocol.err("Loi rang buoc CSDL: " + rootMessage(e));
            }
            return Protocol.err("Loi CSDL: " + rootMessage(e));
        } catch (IllegalArgumentException e) {
            return Protocol.err(e.getMessage());
        }
    }

    private static String rootMessage(Throwable e) {
        String m = e.getMessage();
        return m != null ? m : e.getClass().getSimpleName();
    }

    private String handleListPb() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        for (PhongBan pb : phongBanDao.findAll()) {
            rows.add(new String[]{pb.maPb(), pb.tenPb(), nullToEmpty(pb.moTa())});
        }
        return Protocol.joinOkListPhongBan(rows);
    }

    private String handleListNv() throws SQLException {
        return joinOkNhanVienList(nhanVienDao.findAll());
    }

    private String handleAddPb(String[] p) throws SQLException {
        requireArgs(p, 4);
        PhongBan pb = new PhongBan(p[1], p[2], emptyToNull(p[3]));
        if (phongBanDao.findByMa(pb.maPb()).isPresent()) {
            return Protocol.err("Ma phong ban da ton tai: " + pb.maPb());
        }
        phongBanDao.insert(pb);
        return Protocol.ok("Them phong ban thanh cong: " + pb.maPb());
    }

    private String handleUpdPb(String[] p) throws SQLException {
        requireArgs(p, 4);
        if (phongBanDao.findByMa(p[1]).isEmpty()) {
            return Protocol.err("Khong tim thay phong ban: " + p[1]);
        }
        PhongBan pb = new PhongBan(p[1], p[2], emptyToNull(p[3]));
        phongBanDao.update(pb);
        return Protocol.ok("Cap nhat phong ban thanh cong: " + pb.maPb());
    }

    /**
     * Xóa phòng ban — nghiệp vụ server (đồng bộ với phần client BTL xóa phòng).
     */
    private String handleDelPb(String[] p) throws SQLException {
        requireArgs(p, 2);
        String ma = p[1];
        if (phongBanDao.findByMa(ma).isEmpty()) {
            return Protocol.err("Khong tim thay phong ban: " + ma);
        }
        int nv = phongBanDao.countNhanVienByPhong(ma);
        if (nv > 0) {
            return Protocol.err("Khong the xoa phong ban " + ma + ": con " + nv + " nhan vien");
        }
        if (!phongBanDao.deleteByMa(ma)) {
            return Protocol.err("Xoa phong ban that bai: " + ma);
        }
        return Protocol.ok("Da xoa phong ban: " + ma);
    }

    private String handleListNvPb(String[] p) throws SQLException {
        requireArgs(p, 2);
        return joinOkNhanVienList(nhanVienDao.findByPhongBan(p[1]));
    }

    private String handleListNvQq(String[] p) throws SQLException {
        requireArgs(p, 2);
        return joinOkNhanVienList(nhanVienDao.findByQueQuan(p[1]));
    }

    private static String joinOkNhanVienList(List<NhanVien> list) {
        List<String[]> rows = new ArrayList<>();
        for (NhanVien nv : list) {
            rows.add(new String[]{
                    nv.maNv(),
                    nv.tenNv(),
                    nv.ngaySinh().toString(),
                    nv.queQuan(),
                    nv.maPb()
            });
        }
        return Protocol.joinOkListPhongBan(rows);
    }

    private String handleAddNv(String[] p) throws SQLException {
        requireArgs(p, 6);
        NhanVien nv = parseNhanVien(p, false);
        if (nhanVienDao.findByMa(nv.maNv()).isPresent()) {
            return Protocol.err("Ma nhan vien da ton tai: " + nv.maNv());
        }
        if (phongBanDao.findByMa(nv.maPb()).isEmpty()) {
            return Protocol.err("Khong ton tai phong ban: " + nv.maPb());
        }
        nhanVienDao.insert(nv);
        return Protocol.ok("Them nhan vien thanh cong: " + nv.maNv());
    }

    private String handleUpdNv(String[] p) throws SQLException {
        requireArgs(p, 6);
        NhanVien nv = parseNhanVien(p, true);
        if (nhanVienDao.findByMa(nv.maNv()).isEmpty()) {
            return Protocol.err("Khong tim thay nhan vien: " + nv.maNv());
        }
        if (phongBanDao.findByMa(nv.maPb()).isEmpty()) {
            return Protocol.err("Khong ton tai phong ban: " + nv.maPb());
        }
        nhanVienDao.update(nv);
        return Protocol.ok("Cap nhat nhan vien thanh cong: " + nv.maNv());
    }

    /**
     * Xóa nhân viên — nghiệp vụ server (đồng bộ với phần client BTL xóa nhân viên).
     */
    private String handleDelNv(String[] p) throws SQLException {
        requireArgs(p, 2);
        String ma = p[1];
        Optional<NhanVien> cur = nhanVienDao.findByMa(ma);
        if (cur.isEmpty()) {
            return Protocol.err("Khong tim thay nhan vien: " + ma);
        }
        if (!nhanVienDao.deleteByMa(ma)) {
            return Protocol.err("Xoa nhan vien that bai: " + ma);
        }
        NhanVien nv = cur.get();
        return Protocol.ok("Da xoa nhan vien: " + ma + " (" + nv.tenNv() + ", PB " + nv.maPb() + ")");
    }

    private static NhanVien parseNhanVien(String[] p, boolean forUpdate) {
        String maNv = p[1];
        String ten = p[2];
        LocalDate ns;
        try {
            ns = LocalDate.parse(p[3]);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngay sinh khong hop le (yyyy-MM-dd): " + p[3]);
        }
        String que = p[4];
        String maPb = p[5];
        return new NhanVien(maNv, ten, ns, que, maPb);
    }

    private static void requireArgs(String[] p, int n) {
        if (p.length < n) {
            throw new IllegalArgumentException("Thieu tham so cho lenh (can " + (n - 1) + " tham so)");
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String emptyToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
