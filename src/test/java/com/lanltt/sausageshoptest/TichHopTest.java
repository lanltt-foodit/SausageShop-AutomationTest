package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.AdminProductPage;
import com.lanltt.sausageshoptest.pages.RegisterPage;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Chuong 4 - Kiem thu tich hop (Integration) - 12 test case INT-01..INT-12
 * Chien luoc Bottom-Up: tang DB (View, Stored Procedure) -> Controller -> giao dien
 * Thao tac tren giao dien bang Selenium, doi chieu du lieu trong SQL Server bang JDBC
 * @author Lan LTT
 */
@DisplayName("Ch4 Integration")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class TichHopTest extends BaseTest {

    // ===== Ham ho tro =====

    // Dang ky tai khoan moi qua giao dien, tra ve email
    private String dangKyMoi(String hoTen) {
        String email = emailMoi();
        mo("/Account/Register");
        new RegisterPage(driver).dangKy(hoTen, email, MAT_KHAU, "0901234567", "1 Le Loi, Q1");
        return email;
    }

    // Khach hang dat 1 don gom cac SP (moi id them 1 lan), tra ve ma don
    private int datDon(String diaChi, int... sanPham) {
        dangNhapKhachHang();
        for (int id : sanPham) {
            mo("/Cart/Add/" + id);
        }
        mo("/Cart/Checkout");
        driver.findElement(By.name("address")).sendKeys(diaChi);
        bamVaCho(driver.findElement(By.cssSelector("form[action='/Cart/Checkout'] button[type=submit]")));
        String tb = driver.findElement(By.cssSelector(".alert-success")).getText();
        return Integer.parseInt(tb.substring(tb.indexOf('#') + 1).replaceAll("[^0-9]", ""));
    }

    // Dang xuat khach hang (xoa cookie) roi dang nhap admin
    private void doiSangAdmin() {
        driver.manage().deleteAllCookies();
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
    }

    // ===== Dang ky <-> Users =====

    @Test
    @DisplayName("INT-01: Đăng ký tạo đúng 1 dòng trong Users")
    void int01_dangKyGhiUsers() throws SQLException {
        String email = dangKyMoi("Tich Hop Mot");
        assertEquals(1, DbHelper.so("SELECT COUNT(*) FROM Users WHERE Email = ?", email));
        assertEquals(0, DbHelper.so("SELECT Role FROM Users WHERE Email = ?", email));
        assertEquals("Tich Hop Mot", DbHelper.chuoi("SELECT FullName FROM Users WHERE Email = ?", email));
    }

    @Test
    @DisplayName("INT-02: Mật khẩu phải được lưu dạng băm")
    void int02_matKhauBam() throws SQLException {
        String email = dangKyMoi("Tich Hop Hai");
        String matKhauDb = DbHelper.chuoi("SELECT Password FROM Users WHERE Email = ?", email);
        assertNotEquals(MAT_KHAU, matKhauDb, "Mat khau luu dang chu thuong (plaintext)");
    }

    // ===== Thanh toan <-> Orders, OrderDetails, Products =====

    @Test
    @DisplayName("INT-03: Đặt hàng tạo đơn mới đúng khách, trạng thái Mới, đúng địa chỉ")
    void int03_datHangGhiOrders() throws SQLException {
        int id = datDon("INT-03 dia chi", 1);
        long userId = DbHelper.so("SELECT Id FROM Users WHERE Email = ?", KH_EMAIL);
        assertEquals(userId, DbHelper.so("SELECT UserId FROM Orders WHERE Id = ?", id));
        assertEquals(0, DbHelper.so("SELECT Status FROM Orders WHERE Id = ?", id));
        assertEquals("INT-03 dia chi", DbHelper.chuoi("SELECT Address FROM Orders WHERE Id = ?", id));
    }

    @Test
    @DisplayName("INT-04: Chi tiết đơn đủ 2 dòng, đơn giá = giá sản phẩm")
    void int04_chiTietDon() throws SQLException {
        int id = datDon("INT-04", 1, 5);
        assertEquals(2, DbHelper.so("SELECT COUNT(*) FROM OrderDetails WHERE OrderId = ?", id));
        assertEquals(0, DbHelper.so(
                "SELECT COUNT(*) FROM OrderDetails od JOIN Products p ON p.Id = od.ProductId "
                + "WHERE od.OrderId = ? AND od.UnitPrice <> p.Price", id), "Co dong sai don gia");
    }

    @Test
    @DisplayName("INT-05: TotalAmount đơn mới = tổng chi tiết")
    void int05_tongTienDonMoi() throws SQLException {
        int id = datDon("INT-05", 1, 1, 5);
        long tong = DbHelper.so("SELECT TotalAmount FROM Orders WHERE Id = ?", id);
        long tongChiTiet = DbHelper.so("SELECT SUM(Quantity * UnitPrice) FROM OrderDetails WHERE OrderId = ?", id);
        assertEquals(tongChiTiet, tong);
    }

    @Test
    @DisplayName("INT-06: Tồn kho SP45 giảm 2 sau khi đặt mua 2")
    void int06_truTonKho() throws SQLException {
        long truoc = DbHelper.so("SELECT Stock FROM Products WHERE Id = 45");
        datDon("INT-06", 45, 45);
        long sau = DbHelper.so("SELECT Stock FROM Products WHERE Id = 45");
        assertEquals(truoc - 2, sau, "Ton kho khong giam sau khi dat hang");
    }

    @Test
    @DisplayName("INT-07: Mọi đơn có TotalAmount = tổng chi tiết")
    void int07_toanVenDonHang() throws SQLException {
        long soDonLech = DbHelper.so(
                "SELECT COUNT(*) FROM Orders o WHERE o.TotalAmount <> "
                + "(SELECT ISNULL(SUM(Quantity * UnitPrice), 0) FROM OrderDetails WHERE OrderId = o.Id)");
        assertEquals(0, soDonLech, "So don bi lech tong tien: " + soDonLech);
    }

    // ===== Admin <-> Orders, Dashboard, Revenue, Products =====

    @Test
    @DisplayName("INT-08: Admin đổi trạng thái → DB cập nhật đúng")
    void int08_capNhatTrangThai() throws SQLException {
        int id = datDon("INT-08", 1);
        doiSangAdmin();
        mo("/AdminOrder/Detail/" + id);
        new Select(driver.findElement(By.name("status"))).selectByVisibleText("Vận chuyển");
        bamVaCho(driver.findElement(By.cssSelector("form[action='/AdminOrder/UpdateStatus'] button")));
        assertEquals(1, DbHelper.so("SELECT Status FROM Orders WHERE Id = ?", id));
    }

    @Test
    @DisplayName("INT-09: Doanh thu Dashboard = SUM đơn đã thanh toán trong DB")
    void int09_doanhThuDashboard() throws SQLException {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        mo("/Dashboard");
        // The thu 4 tren Dashboard la Doanh thu
        String doanhThu = driver.findElements(By.cssSelector("h3.fw-bold")).get(3).getText();
        long db = DbHelper.so("SELECT ISNULL(SUM(TotalAmount), 0) FROM Orders WHERE Status = 2");
        assertEquals(db, soTien(doanhThu));
    }

    @Test
    @DisplayName("INT-10: Doanh thu ngày/tháng/năm = sp_GetRevenue (08/05/2026)")
    void int10_doanhThuThuTuc() throws SQLException {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        mo("/AdminRevenue?selectedDate=2026-05-08");
        long ngay = soTien(driver.findElement(By.cssSelector("h4.text-danger")).getText());
        long thang = soTien(driver.findElement(By.cssSelector("h4.text-warning")).getText());
        long nam = soTien(driver.findElement(By.cssSelector("h4.text-success")).getText());
        List<Long> sp = DbHelper.goiThuTuc("{call sp_GetRevenue(?)}", "2026-05-08");
        assertEquals(sp.get(0).longValue(), ngay, "Doanh thu ngay");
        assertEquals(sp.get(1).longValue(), thang, "Doanh thu thang");
        assertEquals(sp.get(2).longValue(), nam, "Doanh thu nam");
    }

    @Test
    @DisplayName("INT-11: Thêm sản phẩm qua giao diện → có trong Products")
    void int11_themSanPham() throws SQLException {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        String ten = "INT11 SP " + System.currentTimeMillis();
        AdminProductPage trang = new AdminProductPage(driver, BASE_URL);
        trang.moTrangThem();
        trang.nhapTen(ten);
        trang.nhapGia("45000");
        trang.bamLuu();
        assertEquals(1, DbHelper.so("SELECT COUNT(*) FROM Products WHERE Name = ?", ten));
        assertEquals(1, DbHelper.so("SELECT CAST(IsActive AS INT) FROM Products WHERE Name = ?", ten));
        assertEquals(45000, DbHelper.so("SELECT Price FROM Products WHERE Name = ?", ten));
    }

    // ===== Tang DB: View =====

    @Test
    @DisplayName("INT-12: vw_Revenue chỉ chứa đơn đã thanh toán")
    void int12_viewDoanhThu() throws SQLException {
        long trongView = DbHelper.so("SELECT COUNT(*) FROM vw_Revenue");
        long daThanhToan = DbHelper.so("SELECT COUNT(*) FROM Orders WHERE Status = 2");
        assertEquals(daThanhToan, trongView);
    }
}