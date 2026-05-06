package com.ltm.btl.protocol;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Giao thức ứng dụng trên TCP: mỗi lệnh / mỗi phản hồi là một dòng văn bản UTF-8 kết thúc bằng {@code \n}.
 * <p>
 * Định dạng: {@code TỪ_KHÓA|tham_số1|tham_số2|...}
 */
public final class Protocol {
    public static final String OK = "OK";
    public static final String ERR = "ERR";

    public static final String CMD_PING = "PING";
    public static final String CMD_LIST_PB = "LIST_PB";
    public static final String CMD_ADD_PB = "ADD_PB";
    public static final String CMD_UPD_PB = "UPD_PB";
    public static final String CMD_DEL_PB = "DEL_PB";

    public static final String CMD_LIST_NV = "LIST_NV";
    public static final String CMD_LIST_NV_PB = "LIST_NV_PB";
    public static final String CMD_LIST_NV_QQ = "LIST_NV_QQ";
    public static final String CMD_ADD_NV = "ADD_NV";
    public static final String CMD_UPD_NV = "UPD_NV";
    public static final String CMD_DEL_NV = "DEL_NV";

    public static final String REC_SEP = ";;";
    public static final String FIELD_SEP = "|";

    private Protocol() {
    }

    public static byte[] lineBytes(String line) {
        return (line + "\n").getBytes(StandardCharsets.UTF_8);
    }

    public static String[] splitCommand(String line) {
        return line.split("\\|", -1);
    }

    public static String joinOkListPhongBan(List<String[]> rows) {
        StringJoiner outer = new StringJoiner(REC_SEP);
        for (String[] r : rows) {
            outer.add(String.join(FIELD_SEP, r));
        }
        return OK + "|" + outer;
    }

    public static List<String[]> parseOkList(String payloadAfterOk) {
        List<String[]> out = new ArrayList<>();
        if (payloadAfterOk == null || payloadAfterOk.isEmpty()) {
            return out;
        }
        for (String rec : payloadAfterOk.split(REC_SEP, -1)) {
            if (rec.isEmpty()) {
                continue;
            }
            out.add(rec.split("\\|", -1));
        }
        return out;
    }

    public static String ok(String message) {
        return OK + "|" + message;
    }

    public static String err(String message) {
        return ERR + "|" + message;
    }
}
