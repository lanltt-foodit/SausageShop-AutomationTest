package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.CartPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M6 Thanh toan - 8 test case CHK-01..CHK-08 (EP, BVA)
 * Luu y: CHK-01, 03, 04 tao don hang that trong DB
 * @author Lan LTT
 */
@DisplayName("M6 Thanh toán")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ThanhToanTest extends BaseTest {

    // Dang nhap, them SP1 vao gio, mo trang thanh toan
    private void chuanBi() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Checkout");
    }

    private void datHang(String diaChi, String ghiChu) {
        WebElement oDiaChi = driver.findElement(By.name("address"));
        if (diaChi != null) {
            oDiaChi.sendKeys(diaChi);
        }
        if (ghiChu != null) {
            driver.findElement(By.name("note")).sendKeys(ghiChu);
        }
        WebElement nut = driver.findElement(By.cssSelector("form[action='/Cart/Checkout'] button[type=submit]"));
        bamVaCho(nut);
    }

    private String thongBaoThanhCong() {
        var ds = driver.findElements(By.cssSelector(".alert-success"));
        return ds.isEmpty() ? "" : ds.get(0).getText();
    }

    @Test
    @DisplayName("CHK-01: Đặt hàng thành công, giỏ về 0")
    void chk01_thanhCong() {
        chuanBi();
        datHang("1 Lê Lợi, Q1, TP.HCM", "Test tu dong CHK-01");
        assertTrue(thongBaoThanhCong().contains("Đặt hàng thành công! Mã đơn hàng: #"),
                "Thong bao: " + thongBaoThanhCong());
        assertEquals(0, new CartPage(driver).soTrenHuyHieu());
    }

    @Test
    @DisplayName("CHK-02: Bỏ trống địa chỉ → không gửi form")
    void chk02_boTrongDiaChi() {
        chuanBi();
        datHang(null, null);
        assertTrue(driver.getCurrentUrl().contains("/Cart/Checkout"));
        assertTrue(oNhapKhongHopLe(driver.findElement(By.name("address"))));
    }

    @Test
    @DisplayName("CHK-03: Địa chỉ chỉ có khoảng trắng phải bị từ chối")
    void chk03_diaChiKhoangTrang() {
        chuanBi();
        datHang("     ", null);
        assertFalse(laTrangLoiHeThong(), "Dia chi toan khoang trang lam loi he thong");
        assertTrue(thongBaoThanhCong().isEmpty(), "Khong duoc tao don voi dia chi rong");
        assertTrue(driver.getCurrentUrl().contains("/Cart/Checkout"), "Phai o lai trang thanh toan de nhap lai");
    }

    @Test
    @DisplayName("CHK-04: Ghi chú trống vẫn đặt được")
    void chk04_ghiChuTrong() {
        chuanBi();
        datHang("2 Lê Lợi, Q1", null);
        assertTrue(thongBaoThanhCong().contains("Đặt hàng thành công"));
    }

    @Test
    @DisplayName("CHK-05: Chưa đăng nhập vào thanh toán → Đăng nhập")
    void chk05_chuaDangNhap() {
        mo("/Cart/Checkout");
        assertTrue(driver.getCurrentUrl().contains("/Account/Login"));
    }

    @Test
    @DisplayName("CHK-06: Giỏ trống vào thanh toán → quay về giỏ")
    void chk06_gioTrong() {
        dangNhapKhachHang();
        mo("/Cart/Checkout");
        assertTrue(driver.getCurrentUrl().endsWith("/Cart"));
    }

    @Test
    @DisplayName("CHK-07: Tổng tiền thanh toán = tổng giỏ (108.000đ)")
    void chk07_tongTien() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Add/1");
        mo("/Cart/Add/5");
        long tongGio = new CartPage(driver).tongCong();
        mo("/Cart/Checkout");
        var gia = driver.findElements(By.cssSelector(".list-group-item .price"));
        long tongThanhToan = soTien(gia.get(gia.size() - 1).getText());
        assertEquals(108000, tongGio);
        assertEquals(tongGio, tongThanhToan);
    }

    @Test
    @DisplayName("CHK-08: Địa chỉ 501 ký tự → báo lỗi, không lỗi hệ thống")
    void chk08_diaChi501() {
        chuanBi();
        datHang(chuoi('A', 501), null);
        assertFalse(laTrangLoiHeThong(), "Khong duoc hien trang loi he thong");
    }
}