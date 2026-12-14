package com.lanltt.sausageshoptest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M9 Bao mat / phan quyen - SEC-01, SEC-02, SEC-04 tu dong (Error guessing)
 * SEC-03 (upload file .html) thu cong
 * @author Lan LTT
 */
@DisplayName("M9 Bảo mật")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class BaoMatTest extends BaseTest {

    @Test
    @DisplayName("SEC-01: Khách hàng vào /Dashboard → Đăng nhập")
    void sec01_khachVaoQuanTri() {
        dangNhapKhachHang();
        mo("/Dashboard");
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"), "Khach vao duoc trang quan tri: " + driver.getCurrentUrl());
    }

    @Test
    @DisplayName("SEC-02: Chưa đăng nhập vào /AdminProduct → Đăng nhập")
    void sec02_chuaDangNhap() {
        mo("/AdminProduct");
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"));
    }

    @Test
    @DisplayName("SEC-04: /Home/GenHash không được công khai")
    void sec04_genHash() {
        mo("/Home/GenHash");
        String src = driver.getPageSource();
        // Chuoi BCrypt co dang $2a$11$...
        assertFalse(src.matches("(?s).*\\$2[aby]\\$\\d\\d\\$.*"), "Trang debug hien chuoi hash cong khai");
    }
}