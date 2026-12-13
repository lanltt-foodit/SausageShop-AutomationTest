package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M1 Dang ky - 14 test case REG-01..REG-14 (EP, BVA)
 * @author Lan LTT
 */
@DisplayName("M1 Đăng ký")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class DangKyTest extends BaseTest {

    private RegisterPage trang() {
        return new RegisterPage(driver).mo(BASE_URL);
    }

    private boolean daChuyenSangLogin() {
        return driver.getCurrentUrl().contains("/Account/Login");
    }

    @Test
    @DisplayName("REG-01: Đăng ký đầy đủ thông tin hợp lệ")
    void reg01_hopLeDayDu() {
        String email = emailMoi();
        trang().dangKy("Lê Test", email, MAT_KHAU, "0901234567", "1 Lê Lợi, Q1");
        assertTrue(daChuyenSangLogin(), "Phai chuyen sang trang Dang nhap");
        dangNhap(email, MAT_KHAU);
        assertTrue(driver.getPageSource().contains("Lê Test"), "Tai khoan moi phai dang nhap duoc");
    }

    @Test
    @DisplayName("REG-02: Đăng ký chỉ với trường bắt buộc")
    void reg02_chiTruongBatBuoc() {
        trang().dangKy("Test Bat Buoc", emailMoi(), MAT_KHAU, null, null);
        assertTrue(daChuyenSangLogin());
    }

    @Test
    @DisplayName("REG-03: Email đã tồn tại")
    void reg03_emailTonTai() {
        trang().dangKy("Trung Email", KH_EMAIL, MAT_KHAU, null, null);
        assertEquals("Email đã được sử dụng", thongBaoLoi());
    }

    @Test
    @DisplayName("REG-04: Email trùng khác hoa thường")
    void reg04_emailHoaThuong() {
        trang().dangKy("Trung Email", KH_EMAIL.toUpperCase(), MAT_KHAU, null, null);
        assertEquals("Email đã được sử dụng", thongBaoLoi());
    }

    // REG-05, 06, 07: bo trong tung truong bat buoc -> trinh duyet chan (EP khong hop le)
    @ParameterizedTest(name = "{0}: Bỏ trống {1}")
    @CsvSource({
        "REG-05, fullName",
        "REG-06, email",
        "REG-07, password"
    })
    void reg05_07_boTrongTruongBatBuoc(String maTC, String truong) {
        RegisterPage p = trang();
        String hoTen = truong.equals("fullName") ? null : "Bo Trong";
        String email = truong.equals("email") ? null : emailMoi();
        String mk = truong.equals("password") ? null : MAT_KHAU;
        p.dangKy(hoTen, email, mk, null, null);
        assertTrue(driver.getCurrentUrl().contains("/Account/Register"), "Form khong duoc gui di");
        assertTrue(oNhapKhongHopLe(p.o(truong)), "O " + truong + " phai bao bat buoc");
    }

    @Test
    @DisplayName("REG-08: Email sai định dạng")
    void reg08_emailSaiDinhDang() {
        RegisterPage p = trang();
        p.dangKy("Sai Email", "abc", MAT_KHAU, null, null);
        assertTrue(oNhapKhongHopLe(p.o("email")));
    }

    @Test
    @DisplayName("REG-09: Mật khẩu 5 ký tự (dưới biên 6)")
    void reg09_matKhau5KyTu() {
        trang().dangKy("Mat Khau Ngan", emailMoi(), "12345", null, null);
        assertFalse(daChuyenSangLogin(), "Khong duoc tao tai khoan voi mat khau 5 ky tu");
        assertFalse(thongBaoLoi().isEmpty(), "Phai co thong bao loi mat khau toi thieu 6 ky tu");
    }

    @Test
    @DisplayName("REG-10: Mật khẩu đúng 6 ký tự (biên)")
    void reg10_matKhau6KyTu() {
        trang().dangKy("Mat Khau Bien", emailMoi(), "123456", null, null);
        assertTrue(daChuyenSangLogin());
    }

    @Test
    @DisplayName("REG-11: Họ tên 150 ký tự (biên trên)")
    void reg11_hoTen150() {
        trang().dangKy(chuoi('A', 150), emailMoi(), MAT_KHAU, null, null);
        assertTrue(daChuyenSangLogin());
    }

    @Test
    @DisplayName("REG-12: Họ tên 151 ký tự (vượt biên)")
    void reg12_hoTen151() {
        trang().dangKy(chuoi('A', 151), emailMoi(), MAT_KHAU, null, null);
        assertFalse(laTrangLoiHeThong(), "Khong duoc hien trang loi he thong");
        assertFalse(thongBaoLoi().isEmpty(), "Phai bao loi do dai ho ten");
    }

    @Test
    @DisplayName("REG-13: Số điện thoại chứa chữ")
    void reg13_sdtChuaChu() {
        trang().dangKy("Sai SDT", emailMoi(), MAT_KHAU, "abcxyz", null);
        assertFalse(daChuyenSangLogin(), "Khong duoc chap nhan SDT chua chu");
    }

    @Test
    @DisplayName("REG-14: Email có khoảng trắng đầu/cuối")
    void reg14_emailKhoangTrang() {
        String email = emailMoi();
        trang().dangKy("Email Space", "  " + email + "  ", MAT_KHAU, null, null);
        assertTrue(daChuyenSangLogin());
        dangNhap(email, MAT_KHAU);
        assertFalse(driver.getCurrentUrl().contains("/Account/Login"), "Phai dang nhap duoc bang email da cat khoang trang");
    }
}