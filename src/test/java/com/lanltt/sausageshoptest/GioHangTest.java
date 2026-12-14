package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.CartPage;
import com.lanltt.sausageshoptest.pages.ProductListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M5 Gio hang - 12 test case CART-01..CART-12 (EP, BVA)
 * SP1 = 35.000d, SP5 = 38.000d, SP23 ton kho 80
 * @author Lan LTT
 */
@DisplayName("M5 Giỏ hàng")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class GioHangTest extends BaseTest {

    private CartPage gio() {
        return new CartPage(driver);
    }

    @Test
    @DisplayName("CART-01: Chưa đăng nhập thêm giỏ → trang Đăng nhập")
    void cart01_chuaDangNhap() {
        new ProductListPage(driver).mo(BASE_URL, null).bamThemGioSanPhamDau();
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"));
    }

    @Test
    @DisplayName("CART-02: Thêm 1 SP → 1 dòng, SL 1, huy hiệu 1")
    void cart02_themMot() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        assertEquals(1, gio().soDong());
        assertEquals(1, gio().soLuong(0));
        assertEquals(1, gio().soTrenHuyHieu());
    }

    @Test
    @DisplayName("CART-03: Thêm cùng SP 2 lần → 1 dòng, SL 2")
    void cart03_themHaiLan() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Add/1");
        assertEquals(1, gio().soDong());
        assertEquals(2, gio().soLuong(0));
    }

    @Test
    @DisplayName("CART-04: Thêm 2 SP khác nhau → tổng 73.000đ")
    void cart04_haiSanPham() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Add/5");
        assertEquals(2, gio().soDong());
        assertEquals(73000, gio().tongCong());
    }

    @Test
    @DisplayName("CART-05: Bấm + → SL 2, thành tiền 70.000đ")
    void cart05_tang() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        bamVaCho(gio().nutTang(0));
        assertEquals(2, gio().soLuong(0));
        assertEquals(70000, gio().thanhTien(0));
    }

    @Test
    @DisplayName("CART-06: Bấm − từ 2 về 1")
    void cart06_giam() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Add/1");
        bamVaCho(gio().nutGiam(0));
        assertEquals(1, gio().soLuong(0));
    }

    @Test
    @DisplayName("CART-07: Bấm − khi SL = 1 → xóa khỏi giỏ")
    void cart07_giamVeKhong() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        bamVaCho(gio().nutGiam(0));
        assertTrue(gio().gioTrong());
    }

    @Test
    @DisplayName("CART-08: Xóa SP, bấm OK → mất khỏi giỏ")
    void cart08_xoaOk() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        gio().nutXoa(1).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        wait.until(d -> gio().gioTrong());
        assertTrue(gio().gioTrong());
    }

    @Test
    @DisplayName("CART-09: Xóa SP, bấm Cancel → vẫn còn")
    void cart09_xoaCancel() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        gio().nutXoa(1).click();
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
        assertEquals(1, gio().soDong());
    }

    @Test
    @DisplayName("CART-10: SL vượt tồn kho (81 > 80) phải bị chặn")
    void cart10_vuotTonKho() {
        dangNhapKhachHang();
        mo("/Cart/Add/23");
        mo("/Cart/Update?id=23&qty=81");
        assertTrue(gio().soLuong(0) <= 80, "So luong trong gio vuot ton kho: " + gio().soLuong(0));
    }

    @Test
    @DisplayName("CART-11: Thêm với SL âm (-5) phải bị chặn")
    void cart11_soLuongAm() {
        dangNhapKhachHang();
        mo("/Cart/Add/1?qty=-5");
        boolean coDongAm = !gio().gioTrong() && gio().soLuong(0) < 0;
        assertFalse(coDongAm, "Gio hang co dong so luong am");
    }

    @Test
    @DisplayName("CART-12: Giỏ trống hiển thị thông báo")
    void cart12_gioTrong() {
        dangNhapKhachHang();
        gio().mo(BASE_URL);
        assertTrue(gio().gioTrong());
        assertTrue(driver.getPageSource().contains("Mua sắm ngay"));
    }
}