package com.ltm.btl.client;

import com.ltm.btl.config.AppConfig;
import com.ltm.btl.protocol.Protocol;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;

public final class ClientSwingApp {
    private JFrame frame;
    private JTextField hostField;
    private JTextField portField;
    private JButton connectButton;
    private JButton disconnectButton;
    private JLabel statusLabel;

    private JTextField delNvField;
    private JTextField delPbField;
    private JTextArea actionResultArea;

    private DefaultTableModel phongBanTableModel;
    private DefaultTableModel nhanVienTableModel;

    private TcpClient client;

    private ClientSwingApp() {
    }

    public static void launch(String[] args) throws Exception {
        AppConfig cfg = new AppConfig();
        String host = args.length > 0 ? args[0] : "localhost";
        int port = cfg.getServerPort();
        SwingUtilities.invokeLater(() -> new ClientSwingApp().initUi(host, port));
    }

    private void initUi(String host, int port) {
        frame = new JFrame("BTL LTM - Quan ly phong ban, nhan vien");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.setMinimumSize(new Dimension(900, 600));

        frame.add(buildConnectionPanel(host, port), BorderLayout.NORTH);
        frame.add(buildTabs(), BorderLayout.CENTER);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildConnectionPanel(String host, int port) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        panel.add(new JLabel("BTL cua K24DTCN205 - Ngo Minh Khue"));
        JPanel row1 = new JPanel();
        row1.add(new JLabel("Host:"));
        hostField = new JTextField(host, 18);
        row1.add(hostField);
        row1.add(new JLabel("Port:"));
        portField = new JTextField(String.valueOf(port), 8);
        row1.add(portField);
        connectButton = new JButton("Ket noi");
        connectButton.addActionListener(e -> doConnect());
        row1.add(connectButton);
        disconnectButton = new JButton("Ngat ket noi");
        disconnectButton.addActionListener(e -> doDisconnect());
        disconnectButton.setEnabled(false);
        row1.add(disconnectButton);

        JPanel row2 = new JPanel(new GridLayout(2, 1));
//        statusLabel = new JLabel("Trang thai: Chua ket noi");
//        row2.add(statusLabel);

        panel.add(row1);
        panel.add(row2);
        return panel;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Xoa du lieu", buildDeletePanel());
        tabs.addTab("Phong ban", buildPhongBanPanel());
        tabs.addTab("Nhan vien", buildNhanVienPanel());
        return tabs;
    }

    private JPanel buildDeletePanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel input = new JPanel(new GridLayout(2, 1, 8, 8));

        JPanel nvRow = new JPanel();
        nvRow.setBorder(BorderFactory.createTitledBorder("Xoa nhan vien"));
        nvRow.add(new JLabel("Ma NV:"));
        delNvField = new JTextField(16);
        nvRow.add(delNvField);
        JButton delNvBtn = new JButton("Xoa NV");
        delNvBtn.addActionListener(e -> doDeleteNhanVien());
        nvRow.add(delNvBtn);

        JPanel pbRow = new JPanel();
        pbRow.setBorder(BorderFactory.createTitledBorder("Xoa phong ban"));
        pbRow.add(new JLabel("Ma PB:"));
        delPbField = new JTextField(16);
        pbRow.add(delPbField);
        JButton delPbBtn = new JButton("Xoa PB");
        delPbBtn.addActionListener(e -> doDeletePhongBan());
        pbRow.add(delPbBtn);

        input.add(nvRow);
        input.add(pbRow);

        actionResultArea = new JTextArea();
        actionResultArea.setEditable(false);
        actionResultArea.setLineWrap(true);
        actionResultArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(actionResultArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Ket qua"));

        root.add(input, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildPhongBanPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel();
        JButton refreshBtn = new JButton("Tai danh sach phong ban");
        refreshBtn.addActionListener(e -> doLoadPhongBan());
        top.add(refreshBtn);

        phongBanTableModel = new DefaultTableModel(new Object[]{"Ma PB", "Ten PB", "Mo ta"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(phongBanTableModel);
        JScrollPane scroll = new JScrollPane(table);

        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildNhanVienPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel();
        JButton refreshBtn = new JButton("Tai danh sach nhan vien");
        refreshBtn.addActionListener(e -> doLoadNhanVien());
        top.add(refreshBtn);

        nhanVienTableModel = new DefaultTableModel(new Object[]{"Ma NV", "Ten NV", "Ngay sinh", "Que quan", "Ma PB"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(nhanVienTableModel);
        JScrollPane scroll = new JScrollPane(table);

        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private void doConnect() {
        String host = hostField.getText().trim();
        String portText = portField.getText().trim();
        if (host.isEmpty() || portText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Nhap day du host va port.", "Thieu thong tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Port phai la so.", "Port khong hop le", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runWithLoading("Dang ket noi...", () -> {
            closeClientQuietly();
            TcpClient newClient = new TcpClient(host, port);
            String ping = newClient.sendLine(Protocol.CMD_PING);
            if (ping == null || !ping.startsWith(Protocol.OK + "|")) {
                newClient.close();
                throw new IOException("Server khong phan hoi dung giao thuc. Ping=" + ping);
            }
            client = newClient;
            return "Ket noi thanh cong " + host + ":" + port + " | " + ping;
        }, this::onConnected);
    }

    private void doDisconnect() {
        closeClientQuietly();
        onDisconnected("Da ngat ket noi.");
    }

    private void doDeleteNhanVien() {
        String maNv = delNvField.getText().trim();
        if (maNv.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Nhap ma nhan vien can xoa.", "Thieu du lieu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runCommand("Dang xoa nhan vien...", Protocol.CMD_DEL_NV + "|" + maNv, raw -> appendActionResult(formatResult(raw)));
    }

    private void doDeletePhongBan() {
        String maPb = delPbField.getText().trim();
        if (maPb.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Nhap ma phong ban can xoa.", "Thieu du lieu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runCommand("Dang xoa phong ban...", Protocol.CMD_DEL_PB + "|" + maPb, raw -> appendActionResult(formatResult(raw)));
    }

    private void doLoadPhongBan() {
        runCommand("Dang tai danh sach phong ban...", Protocol.CMD_LIST_PB, raw -> {
            phongBanTableModel.setRowCount(0);
            if (raw == null || !raw.startsWith(Protocol.OK + "|")) {
                JOptionPane.showMessageDialog(frame, "Tai danh sach that bai: " + raw, "Loi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String payload = raw.length() > 3 ? raw.substring(3) : "";
            List<String[]> rows = Protocol.parseOkList(payload);
            for (String[] row : rows) {
                String ma = row.length > 0 ? row[0] : "";
                String ten = row.length > 1 ? row[1] : "";
                String moTa = row.length > 2 ? row[2] : "";
                phongBanTableModel.addRow(new Object[]{ma, ten, moTa});
            }
        });
    }

    private void doLoadNhanVien() {
        runCommand("Dang tai danh sach nhan vien...", Protocol.CMD_LIST_NV, raw -> {
            nhanVienTableModel.setRowCount(0);
            if (raw == null || !raw.startsWith(Protocol.OK + "|")) {
                JOptionPane.showMessageDialog(frame, "Tai danh sach that bai: " + raw, "Loi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String payload = raw.length() > 3 ? raw.substring(3) : "";
            List<String[]> rows = Protocol.parseOkList(payload);
            for (String[] row : rows) {
                String maNv = row.length > 0 ? row[0] : "";
                String tenNv = row.length > 1 ? row[1] : "";
                String ngaySinh = row.length > 2 ? row[2] : "";
                String queQuan = row.length > 3 ? row[3] : "";
                String maPb = row.length > 4 ? row[4] : "";
                nhanVienTableModel.addRow(new Object[]{maNv, tenNv, ngaySinh, queQuan, maPb});
            }
        });
    }

    private void runCommand(String loadingText, String command, java.util.function.Consumer<String> onSuccess) {
        if (client == null) {
            JOptionPane.showMessageDialog(frame, "Hay ket noi server truoc.", "Chua ket noi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runWithLoading(loadingText, () -> client.sendLine(command), onSuccess);
    }

    private <T> void runWithLoading(String loadingText, Callable<T> task, java.util.function.Consumer<T> onSuccess) {
//        statusLabel.setText("Trang thai: " + loadingText);
        setActionButtonsEnabled(false);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                setActionButtonsEnabled(true);
                try {
                    T result = get();
                    onSuccess.accept(result);
                } catch (Exception e) {
                    handleFailure(e);
                }
            }
        };
        worker.execute();
    }

    private void onConnected(String message) {
//        statusLabel.setText("Trang thai: " + message);
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
    }

    private void onDisconnected(String message) {
//        statusLabel.setText("Trang thai: " + message);
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
    }

    private void handleFailure(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) {
            msg = e.getClass().getSimpleName();
        }
//        statusLabel.setText("Trang thai: Loi - " + msg);
        JOptionPane.showMessageDialog(frame, msg, "Loi thao tac", JOptionPane.ERROR_MESSAGE);
    }

    private void setActionButtonsEnabled(boolean enabled) {
        hostField.setEnabled(enabled && client == null);
        portField.setEnabled(enabled && client == null);
        connectButton.setEnabled(enabled && client == null);
        disconnectButton.setEnabled(enabled && client != null);
    }

    private void closeClientQuietly() {
        if (client == null) {
            return;
        }
        try {
            client.close();
        } catch (IOException ignored) {
            // Ignore close errors while disconnecting.
        }
        client = null;
    }

    private static String formatResult(String raw) {
        if (raw == null) {
            return "[THAT BAI] Server khong tra loi";
        }
        String[] p = Protocol.splitCommand(raw);
        if (p.length == 0) {
            return "[THAT BAI] Phan hoi khong hop le: " + raw;
        }
        String status = p[0];
        String msg = p.length > 1 ? raw.substring(status.length() + 1) : "";
        if (Protocol.OK.equals(status)) {
            return "[THANH CONG] " + msg;
        }
        if (Protocol.ERR.equals(status)) {
            return "[THAT BAI] " + msg;
        }
        return "[THONG BAO] " + raw;
    }

    private void appendActionResult(String result) {
        if (actionResultArea.getText().isBlank()) {
            actionResultArea.setText(result);
        } else {
            actionResultArea.append("\n" + result);
        }
    }
}
