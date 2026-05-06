package com.ltm.btl;

import com.ltm.btl.client.BtlXoaClient;
import com.ltm.btl.client.ClientSwingApp;
import com.ltm.btl.client.TcpClient;
import com.ltm.btl.config.AppConfig;
import com.ltm.btl.protocol.Protocol;

import java.util.Scanner;

public class MainClient {
    public static void main(String[] args) throws Exception {
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg)) {
                runCli(args);
                return;
            }
        }
        ClientSwingApp.launch(args);
    }

    private static void runCli(String[] args) throws Exception {
        AppConfig cfg = new AppConfig();
        String host = args.length > 0 ? args[0] : "localhost";
        int port = cfg.getServerPort();

        System.out.println("Client kết nối " + host + ":" + port);
        try (Scanner scanner = new Scanner(System.in);
             TcpClient client = new TcpClient(host, port)) {
            String pong = client.sendLine(Protocol.CMD_PING);
            BtlXoaClient.hienThiPhanHoiServer(pong);

            while (true) {
                System.out.println();
                System.out.println("========== MENU CLIENT ==========");
                System.out.println("1. BTL cá nhân: Xóa NV / Xóa phòng + hiển thị kết quả");
                System.out.println("0. Thoát");
                System.out.print("Chon: ");
                String c = scanner.nextLine().trim();
                switch (c) {
                    case "1" -> BtlXoaClient.runMenu(client, scanner);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Không hợp lệ.");
                }
            }
        }
    }

}
