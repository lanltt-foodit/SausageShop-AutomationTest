package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.CartPage;
import com.lanltt.sausageshoptest.pages.LoginPage;
import com.lanltt.sausageshoptest.pages.ProductListPage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Chuong 3 - Kiem thu hop trang (White-box) - 15 test case WB-01..WB-15
 * - AccountController.Login       : Basis Path, V(G) = 7 -> WB-01..07
 * - CartController.Update         : Basis Path, V(G) = 3 -> WB-08..10
 * - AdminOrderController.UpdateStatus : Basis Path, V(G) = 3 -> WB-11..13
 * - ProductController.Index       : Branch Coverage      -> WB-14, 15
 * Moi test di qua dung 1 duong doc lap trong ma nguon
 * @author Lan LTT
 */
@DisplayName("Ch3 White-box")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class HopTrangTest extends BaseTest {

    private static final String LOI_TRONG = "Vui lòng nhập đầy đủ thông tin";
    private static final String LOI_SAI = "Email hoặc mật khẩu không đúng";

    // ===== Ham ho tro =====

    // Bo thuoc tinh required de gui duoc o rong len server (di vao nhanh kiem tra rong)
    private void boRequired() {
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelectorAll('[required]').forEach(function(e){e.removeAttribute('required');});");
    }

    // Gui POST truc tiep bang form tam (gia lap request khong qua giao dien)
    private void guiPost(String duongDan, String... cap) {
        WebElement body = driver.findElement(By.tagName("body"));
        ((JavascriptExecutor) driver).executeScript(
                "var f = document.createElement('form'); f.method = 'post'; f.action = arguments[0];"
                + "var a = arguments[1];"
                + "for (var i = 0; i < a.length; i += 2) {"
                + "  var o = document.createElement('input'); o.type = 'hidden'; o.name = a[i]; o.value = a[i + 1]; f.appendChild(o);"
                + "}"
                + "document.body.appendChild(f); f.submit();", duongDan, List.of(cap));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(body));
        } catch (TimeoutException e) {
            // trang khong tai lai
        }
    }

    // Trang thai hien tai cua don hang (can dang nhap admin)
    private String trangThaiDon(int id) {
        mo("/AdminOrder/Detail/" + id);
        return new Select(driver.findElement(By.name("status"))).getFirstSelectedOption().getText().trim();
    }

    // ===== AccountController.Login - V(G) = 7 =====

    @Test
    @DisplayName("WB-01: Login P1 - email rỗng → nhánh kiểm tra rỗng")
    void wb01_emailRong() {
        mo("/Account/Login");
        boRequired();
        new LoginPage(driver).dangNhap("", MAT_KHAU);
        assertEquals(LOI_TRONG, thongBaoLoi());
    }

    @Test
    @DisplayName("WB-02: Login P2 - mật khẩu rỗng → nhánh kiểm tra rỗng")
    void wb02_matKhauRong() {
        mo("/Account/Login");
        boRequired();
        new LoginPage(driver).dangNhap(ADMIN_EMAIL, "");
        assertEquals(LOI_TRONG, thongBaoLoi());
    }

    @Test
    @DisplayName("WB-03: Login P3 - user == null")
    void wb03_khongCoUser() {
        dangNhap("x@x.vn", MAT_KHAU);
        assertEquals(LOI_SAI, thongBaoLoi());
    }

    @Test
    @DisplayName("WB-04: Login P4 - isValid == false")
    void wb04_saiMatKhau() {
        dangNhap(KH_EMAIL, "sai123");
        assertEquals(LOI_SAI, thongBaoLoi());
    }

    @Test
    @DisplayName("WB-05: Login P5 - Role == 1 → Dashboard")
    void wb05_admin() {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        assertTrue(driver.getCurrentUrl().contains("/Dashboard"), driver.getCurrentUrl());
    }

    @Test
    @DisplayName("WB-06: Login P6 - Role 0, returnUrl null → '/'")
    void wb06_khachVeTrangChu() {
        dangNhap(KH_EMAIL, MAT_KHAU);
        assertEquals(BASE_URL + "/", driver.getCurrentUrl());
    }

    @Test
    @DisplayName("WB-07: Login P7 - Role 0, có returnUrl → /Cart")
    void wb07_khachCoReturnUrl() {
        mo("/Account/Login?returnUrl=/Cart");
        new LoginPage(driver).dangNhap(KH_EMAIL, MAT_KHAU);
        assertTrue(driver.getCurrentUrl().endsWith("/Cart"), driver.getCurrentUrl());
    }

    // ===== CartController.Update - V(G) = 3 =====

    @Test
    @DisplayName("WB-08: Update P1 - item == null → giỏ không đổi")
    void wb08_idKhongCoTrongGio() {
        // Them vao gio bat buoc dang nhap (CartController.Add)
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Update?id=999&qty=3");
        CartPage gio = new CartPage(driver);
        assertEquals(1, gio.soDong());
        assertEquals(1, gio.soLuong(0));
    }

    @Test
    @DisplayName("WB-09: Update P2 - qty <= 0 → xóa SP khỏi giỏ")
    void wb09_qtyBang0() {
        // Them vao gio bat buoc dang nhap (CartController.Add)
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        // Kiem tra dieu kien truoc: gio phai co SP1 (tranh pass gia)
        assertEquals(1, new CartPage(driver).soDong(), "Chua them duoc SP vao gio");
        mo("/Cart/Update?id=1&qty=0");
        assertTrue(new CartPage(driver).gioTrong());
    }

    @Test
    @DisplayName("WB-10: Update P3 - qty > 0 → cập nhật số lượng")
    void wb10_qtyDuong() {
        // Them vao gio bat buoc dang nhap (CartController.Add)
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Update?id=1&qty=4");
        assertEquals(4, new CartPage(driver).soLuong(0));
    }

    // ===== AdminOrderController.UpdateStatus - V(G) = 3 =====

    @Test
    @DisplayName("WB-11: UpdateStatus P1 - không phải admin → Đăng nhập, DB không đổi")
    void wb11_khongPhaiAdmin() {
        dangNhapKhachHang();
        guiPost("/AdminOrder/UpdateStatus", "id", "8", "status", "2");
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"), driver.getCurrentUrl());
        // Kiem tra lai bang tai khoan admin
        driver.manage().deleteAllCookies();
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        assertNotEquals("Thanh toán", trangThaiDon(8), "Khach hang doi duoc trang thai don");
    }

    @Test
    @DisplayName("WB-12: UpdateStatus P2 - order == null → không lỗi hệ thống")
    void wb12_donKhongTonTai() {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        guiPost("/AdminOrder/UpdateStatus", "id", "9999", "status", "1");
        String src = driver.getPageSource();
        assertFalse(src.contains("HTTP ERROR 500") || src.contains("An error occurred"), "Loi he thong khi don khong ton tai");
    }

    @Test
    @DisplayName("WB-13: UpdateStatus P3 - order tồn tại → cập nhật")
    void wb13_capNhatDon() {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        guiPost("/AdminOrder/UpdateStatus", "id", "8", "status", "1");
        assertEquals("Vận chuyển", trangThaiDon(8));
    }

    // ===== ProductController.Index - Branch Coverage =====

    @Test
    @DisplayName("WB-14: Index - tất cả điều kiện lọc = true")
    void wb14_tatCaDieuKien() {
        mo("/Product?categoryId=3&brandId=5&search=" + URLEncoder.encode("Phô", StandardCharsets.UTF_8) + "&sort=price_asc");
        ProductListPage trang = new ProductListPage(driver);
        // Du lieu goc: 4 SP LC Foods + Cocktail co chu "Phô" (id 42, 43, 44, 46)
        assertEquals(4, trang.soTheTrenTrang());
        for (String ten : trang.danhSachTen()) {
            assertTrue(ten.contains("Phô"), ten);
        }
        for (String pl : trang.danhSachPhanLoai()) {
            assertTrue(pl.contains("LC Foods") && pl.contains("Cocktail"), pl);
        }
        assertEquals(List.of(25000L, 68000L, 72000L, 75000L), trang.danhSachGia());
    }

    @Test
    @DisplayName("WB-15: Index - sort lạ → nhánh mặc định (mới nhất)")
    void wb15_sortLa() {
        mo("/Product");
        List<String> macDinh = new ProductListPage(driver).danhSachTen();
        mo("/Product?sort=abc");
        assertFalse(laTrangLoiHeThong());
        assertEquals(macDinh, new ProductListPage(driver).danhSachTen());
    }
}