package com.ltm.btl.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final int serverPort;

    public AppConfig() {
        Properties p = new Properties();
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("Thieu file application.properties trong classpath");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Khong doc duoc application.properties", e);
        }
        this.dbUrl = require(p, "db.url");
        this.dbUser = require(p, "db.user");
        this.dbPassword = p.getProperty("db.password", "");
        this.serverPort = Integer.parseInt(p.getProperty("server.port", "5000"));
    }

    private static String require(Properties p, String key) {
        String v = p.getProperty(key);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Thieu cau hinh: " + key);
        }
        return v.trim();
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public int getServerPort() {
        return serverPort;
    }
}
