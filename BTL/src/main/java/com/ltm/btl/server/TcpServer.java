package com.ltm.btl.server;

import com.ltm.btl.config.AppConfig;
import com.ltm.btl.dao.NhanVienDao;
import com.ltm.btl.dao.PhongBanDao;
import com.ltm.btl.db.DataSource;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {
    private final AppConfig config;
    private final PhongBanDao phongBanDao;
    private final NhanVienDao nhanVienDao;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public TcpServer(AppConfig config, PhongBanDao phongBanDao, NhanVienDao nhanVienDao) {
        this.config = config;
        this.phongBanDao = phongBanDao;
        this.nhanVienDao = nhanVienDao;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(config.getServerPort())) {
            System.out.println("Server TCP lang nghe cong " + config.getServerPort());
            while (true) {
                Socket client = serverSocket.accept();
                pool.execute(new ClientHandler(client, phongBanDao, nhanVienDao));
            }
        }
    }
}
