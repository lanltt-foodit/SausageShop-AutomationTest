package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.AdminProductPage;
import com.lanltt.sausageshoptest.pages.ProductListPage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M7 Admin San pham - 8 test case APRD-01..APRD-08 (EP, BVA)
 * Moi test tu tao 1 san pham rieng "Auto SP <thoi gian>" de khong phu thuoc nhau
 * @author Lan LTT
 */
@DisplayName("M7 Admin Sản phẩm")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class AdminSanPhamTest extends BaseTest {

    private AdminProductPage trang;

    @BeforeEach
    void dangNhapAdmin() {
        dangNhap(ADMIN_EMAIL, MAT_KHAU);
        trang = new AdminProductPage(driver, BASE_URL);
    }

    // Tao san pham test gia 50000, tra ve ten
    private String taoSanPhamTest() {
        String ten = "Auto SP " + System.currentTimeMillis();
        trang.moTrangThem();
        trang.nhapTen(ten);
        trang.nhapGia("50000");
        trang.bamLuu();
        return ten;
    }

    private int idCua(String ten) {
        trang.timTheoTen(ten);
        return trang.idDongDau();
    }

    @Test
    @DisplayName("APRD-01: Thêm sản phẩm hợp lệ")
    void aprd01_themHopLe() {
        String ten = taoSanPhamTest();
        assertTrue(driver.getCurrentUrl().endsWith("/AdminProduct"), "Phai ve danh sach: " + driver.getCurrentUrl());
        assertEquals(ten, trang.tenDongDau());
    }

    @Test
    @DisplayName("APRD-02: Bỏ trống tên → không gửi form")
    void aprd02_boTrongTen() {
        trang.moTrangThem();
        trang.nhapGia("50000");
        trang.bamLuu();
        assertTrue(driver.getCurrentUrl().contains("/AdminProduct/Create"));
        assertTrue(oNhapKhongHopLe(trang.o("Name")));
    }

    @Test
    @DisplayName("APRD-03: Giá âm khi thêm → không gửi form")
    void aprd03_giaAmKhiThem() {
        trang.moTrangThem();
        trang.nhapTen("Auto SP gia am");
        trang.nhapGia("-1000");
        trang.bamLuu();
        assertTrue(driver.getCurrentUrl().contains("/AdminProduct/Create"));
        assertTrue(oNhapKhongHopLe(trang.o("Price")));
    }

    @Test
    @DisplayName("APRD-04: Giá âm khi SỬA → không được lưu")
    void aprd04_giaAmKhiSua() {
        String ten = taoSanPhamTest();
        int id = idCua(ten);
        trang.moTrangSua(id);
        trang.nhapGia("-1000");
        trang.bamLuu();
        trang.timTheoTen(ten);
        long gia = soTien(trang.giaDongDau());
        assertTrue(gia >= 0, "He thong luu gia am: " + gia);
    }

    @Test
    @DisplayName("APRD-05: Sửa giá thành 60.000đ")
    void aprd05_suaGia() {
        String ten = taoSanPhamTest();
        int id = idCua(ten);
        trang.moTrangSua(id);
        trang.nhapGia("60000");
        trang.bamLuu();
        trang.timTheoTen(ten);
        assertEquals(60000, soTien(trang.giaDongDau()));
    }

    @Test
    @DisplayName("APRD-06: Bỏ tick Đang bán → khách không thấy SP")
    void aprd06_anSanPham() {
        String ten = taoSanPhamTest();
        int id = idCua(ten);
        trang.moTrangSua(id);
        trang.boTickHienThi();
        trang.bamLuu();
        // Trang khach hang tim dung ten san pham vua an
        mo("/Product?search=" + URLEncoder.encode(ten, StandardCharsets.UTF_8));
        assertEquals(0, new ProductListPage(driver).tongSoTimThay(), "San pham da an van hien voi khach");
    }

    @Test
    @DisplayName("APRD-07: Xóa sản phẩm chưa có trong đơn")
    void aprd07_xoaSanPhamMoi() {
        String ten = taoSanPhamTest();
        int id = idCua(ten);
        trang.bamXoa(id);
        trang.timTheoTen(ten);
        assertEquals(0, trang.soDong());
    }

    @Test
    @DisplayName("APRD-08: Xóa SP đã có trong đơn → báo lỗi thân thiện")
    void aprd08_xoaSanPhamCoDon() {
        trang.timTheoTen("CP Xúc Xích Winner");
        trang.bamXoa(1);
        assertFalse(laTrangLoiHeThong(), "Xoa SP da co don hang lam loi he thong");
        trang.timTheoTen("CP Xúc Xích Winner");
        assertTrue(trang.coSanPham(1), "SP 1 khong duoc bi xoa");
    }
}