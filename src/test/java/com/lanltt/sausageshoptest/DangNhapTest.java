package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2 Dang nhap - 12 test case LOG-01..LOG-12 (Decision Table, Error guessing)
 * @author Lan LTT
 */
@DisplayName("M2 Đăng nhập")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class DangNhapTest extends BaseTest {

    private LoginPage trang() {
        return new LoginPage(driver).mo(BASE_URL);
    }

    @Test
    @DisplayName("LOG-01: Admin đăng nhập đúng → Dashboard")
    void log01_admin() {
        trang().dangNhap(ADMIN_EMAIL, MAT_KHAU);
        assertTrue(driver.getCurrentUrl().contains("/Dashboard"));
    }

    @Test
    @DisplayName("LOG-02: Khách hàng đăng nhập đúng → trang chủ")
    void log02_khachHang() {
        trang().dangNhap(KH_EMAIL, MAT_KHAU);
        assertEquals(BASE_URL + "/", driver.getCurrentUrl());
        assertTrue(driver.findElement(By.cssSelector(".dropdown-toggle")).getText().contains("Nguyễn Văn An"));
    }

    // Bang quyet dinh: R3 email dung/mat khau sai, R4 email khong ton tai
    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource({
        "LOG-03, khachhang1@gmail.com, sai123",
        "LOG-04, khongco@test.vn, 123456"
    })
    void log03_04_saiThongTin(String maTC, String email, String mk) {
        trang().dangNhap(email, mk);
        assertEquals("Email hoặc mật khẩu không đúng", thongBaoLoi());
    }

    @Test
    @DisplayName("LOG-05: Bỏ trống email và mật khẩu")
    void log05_boTrong() {
        LoginPage p = trang();
        driver.findElement(By.cssSelector("form button[type=submit]")).click();
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"));
        assertTrue(oNhapKhongHopLe(p.oEmail()));
    }

    @Test
    @DisplayName("LOG-06: Email viết hoa vẫn đăng nhập được")
    void log06_emailHoa() {
        trang().dangNhap(ADMIN_EMAIL.toUpperCase(), MAT_KHAU);
        assertTrue(driver.getCurrentUrl().contains("/Dashboard"));
    }

    @Test
    @DisplayName("LOG-07: Mật khẩu có khoảng trắng cuối phải bị từ chối")
    void log07_matKhauCoKhoangTrang() {
        trang().dangNhap(KH_EMAIL, MAT_KHAU + " ");
        assertEquals("Email hoặc mật khẩu không đúng", thongBaoLoi(),
                "Mat khau '123456 ' khong duoc chap nhan");
    }

    @Test
    @DisplayName("LOG-08: Đăng xuất xóa phiên")
    void log08_dangXuat() {
        trang().dangNhap(KH_EMAIL, MAT_KHAU);
        assertTrue(chuMenu().contains("Nguyễn Văn An"), "Dang nhap truoc khi dang xuat");
        driver.findElement(By.cssSelector(".dropdown-toggle")).click();
        var linkDangXuat = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/Account/Logout']")));
        bamJs(linkDangXuat);
        // Cho toi da 10 giay den khi menu hien lai chu "Đăng nhập"
        try {
            wait.until(d -> {
                try {
                    return chuMenu().contains("Đăng nhập");
                } catch (RuntimeException ex) {
                    return false; // trang dang tai lai, thu lai
                }
            });
        } catch (TimeoutException e) {
            // de assert ben duoi bao loi kem noi dung menu
        }
        String menu = chuMenu();
        assertTrue(menu.contains("Đăng nhập"), "Menu phai hien lai 'Đăng nhập'. Menu hien tai: " + menu);
        assertFalse(menu.contains("Nguyễn Văn An"), "Khong con ten nguoi dung sau khi dang xuat");
    }

    @Test
    @DisplayName("LOG-09: Quay lại giỏ hàng sau đăng nhập (returnUrl)")
    void log09_returnUrl() {
        mo("/Cart/Add/1");
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"));
        new LoginPage(driver).dangNhap(KH_EMAIL, MAT_KHAU);
        assertTrue(driver.getCurrentUrl().endsWith("/Cart"));
    }

    @Test
    @DisplayName("LOG-10: Chèn SQL vào mật khẩu bị từ chối")
    void log10_sqlInjection() {
        trang().dangNhap(ADMIN_EMAIL, "' OR '1'='1");
        assertEquals("Email hoặc mật khẩu không đúng", thongBaoLoi());
        assertFalse(driver.getCurrentUrl().contains("/Dashboard"));
    }

    @Test
    @DisplayName("LOG-11: returnUrl ra ngoài website (Open Redirect)")
    void log11_openRedirect() {
        mo("/Account/Login?returnUrl=https://example.com");
        new LoginPage(driver).dangNhap(KH_EMAIL, MAT_KHAU);
        assertTrue(driver.getCurrentUrl().startsWith(BASE_URL),
                "Khong duoc chuyen sang website ngoai: " + driver.getCurrentUrl());
    }

    @Test
    @DisplayName("LOG-12: Ô mật khẩu được che ký tự")
    void log12_oMatKhauAn() {
        assertEquals("password", trang().oMatKhau().getDomAttribute("type"));
    }
}