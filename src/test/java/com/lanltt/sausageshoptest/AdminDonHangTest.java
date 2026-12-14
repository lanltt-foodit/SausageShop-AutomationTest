package com.lanltt.sausageshoptest;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M8 Admin Don hang - 6 test case AORD-01..AORD-06 (EP, State Transition)
 * Trang thai: S0 Moi -> S1 Van chuyen -> S2 Thanh toan
 * Moi test tu tao 1 don hang moi bang tai khoan khach hang
 * @author Lan LTT
 */
@DisplayName("M8 Admin Đơn hàng")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class AdminDonHangTest extends BaseTest {

    // Khach dat 1 don moi, lay ma don, roi dang nhap lai bang admin
    private int taoDonMoi() {
        dangNhapKhachHang();
        mo("/Cart/Add/1");
        mo("/Cart/Checkout");
        driver.findElement(By.name("address")).sendKeys("Don test B4c");
        bamVaCho(driver.findElement(By.cssSelector("form[action='/Cart/Checkout'] button[type=submit]")));
        String tb = driver.findElement(By.cssSelector(".alert-success")).getText();
        int id = Integer.parseInt(tb.substring(tb.indexOf('#') + 1).replaceAll("[^0-9]", ""));
        // Xoa cookie de dang xuat khach hang
        driver.manage().deleteAllCookies();
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        return id;
    }

    // Chon trang thai moi o trang chi tiet don roi bam Cap nhat
    private void capNhat(int id, String trangThai) {
        mo("/AdminOrder/Detail/" + id);
        new Select(driver.findElement(By.name("status"))).selectByVisibleText(trangThai);
        bamVaCho(driver.findElement(By.cssSelector("form[action='/AdminOrder/UpdateStatus'] button")));
    }

    // Trang thai hien tai cua don
    private String trangThai(int id) {
        mo("/AdminOrder/Detail/" + id);
        return new Select(driver.findElement(By.name("status"))).getFirstSelectedOption().getText().trim();
    }

    @Test
    @DisplayName("AORD-01: Lọc trạng thái Mới → chỉ hiện đơn Mới")
    void aord01_locMoi() {
        taoDonMoi();
        mo("/AdminOrder?status=0");
        List<WebElement> nhan = driver.findElements(By.cssSelector("table tbody tr td .badge"));
        assertFalse(nhan.isEmpty(), "Khong co don nao");
        for (WebElement n : nhan) {
            assertEquals("Mới", n.getText().trim());
        }
    }

    @Test
    @DisplayName("AORD-02: Mới → Vận chuyển (hợp lệ)")
    void aord02_moiSangVanChuyen() {
        int id = taoDonMoi();
        capNhat(id, "Vận chuyển");
        assertEquals("Vận chuyển", trangThai(id));
    }

    @Test
    @DisplayName("AORD-03: Vận chuyển → Thanh toán (hợp lệ)")
    void aord03_vanChuyenSangThanhToan() {
        int id = taoDonMoi();
        capNhat(id, "Vận chuyển");
        capNhat(id, "Thanh toán");
        assertEquals("Thanh toán", trangThai(id));
    }

    @Test
    @DisplayName("AORD-04: Thanh toán → Mới (chuyển lùi, phải bị chặn)")
    void aord04_chuyenLui() {
        int id = taoDonMoi();
        capNhat(id, "Vận chuyển");
        capNhat(id, "Thanh toán");
        capNhat(id, "Mới");
        assertEquals("Thanh toán", trangThai(id), "He thong cho chuyen lui trang thai");
    }

    @Test
    @DisplayName("AORD-05: Mới → Thanh toán (bỏ qua bước, phải bị chặn)")
    void aord05_boQuaBuoc() {
        int id = taoDonMoi();
        capNhat(id, "Thanh toán");
        assertEquals("Mới", trangThai(id), "He thong cho bo qua buoc Van chuyen");
    }

    @Test
    @DisplayName("AORD-06: Chi tiết đơn #8 đủ thông tin, tổng 93.000đ")
    void aord06_chiTietDon() {
        // Test nay khong goi taoDonMoi nen phai tu dang nhap admin
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        mo("/AdminOrder/Detail/8");
        String trang = driver.findElement(By.tagName("body")).getText();
        assertTrue(trang.contains("Khách hàng:"));
        assertTrue(trang.contains("126 Xa Củ Chi"), "Thieu dia chi");
        assertTrue(trang.contains("Giao ngoài giờ hành chánh"), "Thieu ghi chu");
        assertEquals(2, driver.findElements(By.cssSelector("table tbody tr")).size());
        String tong = driver.findElement(By.cssSelector("tfoot td:last-child")).getText();
        assertEquals(93000, soTien(tong));
    }
}