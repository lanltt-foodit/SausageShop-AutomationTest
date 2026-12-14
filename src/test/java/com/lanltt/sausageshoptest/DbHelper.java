package com.lanltt.sausageshoptest;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Ket noi SQL Server bang JDBC de doi chieu du lieu (Integration UI -> DB)
 * Tai khoan tester chi co quyen doc/ghi + EXECUTE, cong TCP 14330
 * @author Lan LTT
 */
public class DbHelper {

    private static final String URL = "jdbc:sqlserver://localhost:14330;databaseName=SausageShopDB;"
            + "user=tester;password=Tester@2026;encrypt=true;trustServerCertificate=true";

    private DbHelper() {
    }

    public static Connection ketNoi() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Gan tham so ? theo thu tu
    private static void ganThamSo(PreparedStatement ps, Object... thamSo) throws SQLException {
        for (int i = 0; i < thamSo.length; i++) {
            ps.setObject(i + 1, thamSo[i]);
        }
    }

    // Lay gia tri cot dau tien cua dong dau tien dang so (COUNT, SUM, Id...)
    public static long so(String sql, Object... thamSo) throws SQLException {
        try (Connection c = ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    // Lay gia tri cot dau tien cua dong dau tien dang chuoi
    public static String chuoi(String sql, Object... thamSo) throws SQLException {
        try (Connection c = ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // Goi stored procedure tra ve nhieu bang, lay o dau tien cua tung bang
    // Chi lay bang co o dau tien la so (bo qua bang bieu do co cot ngay dang chuoi)
    public static List<Long> goiThuTuc(String sql, Object... thamSo) throws SQLException {
        List<Long> ketQua = new ArrayList<>();
        try (Connection c = ketNoi(); CallableStatement cs = c.prepareCall(sql)) {
            ganThamSo(cs, thamSo);
            boolean coBang = cs.execute();
            while (true) {
                if (coBang) {
                    try (ResultSet rs = cs.getResultSet()) {
                        if (rs.next()) {
                            Object o = rs.getObject(1);
                            if (o instanceof Number n) {
                                ketQua.add(n.longValue());
                            }
                        }
                    }
                } else if (cs.getUpdateCount() == -1) {
                    break;
                }
                coBang = cs.getMoreResults();
            }
        }
        return ketQua;
    }
}