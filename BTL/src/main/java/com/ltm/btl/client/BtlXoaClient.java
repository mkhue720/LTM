package com.ltm.btl.client;

import com.ltm.btl.protocol.Protocol;

import java.io.IOException;
import java.util.Scanner;

/**
 * Phần BTL cá nhân: xóa nhân viên, xóa phòng ban, hiển thị kết quả thao tác từ server.
 */
public final class BtlXoaClient {
    private BtlXoaClient() {
    }

    public static void runMenu(TcpClient client, Scanner scanner) throws IOException {
        while (true) {
            System.out.println();
            System.out.println("=== BTL cá nhân: Xóa & hiển thị kết quả ===");
            System.out.println("1. Xóa nhân viên (theo mã)");
            System.out.println("2. Xóa phòng ban (theo mã, chỉ khi không còn nhân viên)");
            System.out.println("0. Quay lại menu chính");
            System.out.print("Chon: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1" -> xoaNhanVien(client, scanner);
                case "2" -> xoaPhongBan(client, scanner);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Không hợp lệ.");
            }
        }
    }

    private static void xoaNhanVien(TcpClient client, Scanner scanner) throws IOException {
        System.out.print("Nhập mã nhân viên cần xóa: ");
        String ma = scanner.nextLine().trim();
        if (ma.isEmpty()) {
            hienThiKetQua(false, "Bạn chưa nhập mã nhân viên.");
            return;
        }
        String cmd = Protocol.CMD_DEL_NV + "|" + ma;
        String raw = client.sendLine(cmd);
        hienThiPhanHoiServer(raw);
    }

    private static void xoaPhongBan(TcpClient client, Scanner scanner) throws IOException {
        System.out.print("Nhập mã phòng ban cần xóa: ");
        String ma = scanner.nextLine().trim();
        if (ma.isEmpty()) {
            hienThiKetQua(false, "Bạn chưa nhập mã phòng ban.");
            return;
        }
        String cmd = Protocol.CMD_DEL_PB + "|" + ma;
        String raw = client.sendLine(cmd);
        hienThiPhanHoiServer(raw);
    }

    /**
     * Hiển thị kết quả xóa (hoặc lỗi) theo phản hồi chuẩn {@code OK|...} / {@code ERR|...}.
     */
    public static void hienThiPhanHoiServer(String raw) {
        if (raw == null) {
            hienThiKetQua(false, "Server không trả lời (kết nối bị ngắt?).");
            return;
        }
        String[] p = Protocol.splitCommand(raw);
        if (p.length == 0) {
            hienThiKetQua(false, "Phản hồi không hợp lệ.");
            return;
        }
        String status = p[0];
        String msg = p.length > 1 ? raw.substring(status.length() + 1) : "";
        if (Protocol.OK.equals(status)) {
            hienThiKetQua(true, msg);
        } else if (Protocol.ERR.equals(status)) {
            hienThiKetQua(false, msg);
        } else {
            hienThiKetQua(false, raw);
        }
    }

    public static void hienThiKetQua(boolean thanhCong, String chiTiet) {
        if (thanhCong) {
            System.out.println("[THÀNH CÔNG] " + chiTiet);
        } else {
            System.out.println("[THẤT BẠI] " + chiTiet);
        }
    }
}
