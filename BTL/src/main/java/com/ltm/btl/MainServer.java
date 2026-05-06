package com.ltm.btl;

import com.ltm.btl.config.AppConfig;
import com.ltm.btl.dao.NhanVienDao;
import com.ltm.btl.dao.PhongBanDao;
import com.ltm.btl.db.DataSource;
import com.ltm.btl.server.TcpServer;

public class MainServer {
    public static void main(String[] args) throws Exception {
        AppConfig cfg = new AppConfig();
        DataSource ds = new DataSource(cfg);
        PhongBanDao phongBanDao = new PhongBanDao(ds);
        NhanVienDao nhanVienDao = new NhanVienDao(ds);
        new TcpServer(cfg, phongBanDao, nhanVienDao).start();
    }
}
