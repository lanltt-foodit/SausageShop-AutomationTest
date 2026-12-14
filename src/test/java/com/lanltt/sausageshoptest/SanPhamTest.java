package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.ProductListPage;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M3 San pham - 16 test case PRD-01..PRD-16 (EP, BVA, Decision Table, Error guessing)
 * Du lieu goc: 50 SP hien thi, 9 SP/trang -> 6 trang
 * @author Lan LTT
 */
@DisplayName("M3 Sản phẩm")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class SanPhamTest extends BaseTest {

    private ProductListPage trang(String query) {
        return new ProductListPage(driver).mo(BASE_URL, query);
    }

    @Test
    @DisplayName("PRD-01: Danh sách mặc định 50 SP, trang 1 có 9 SP")
    void prd01_macDinh() {
        ProductListPage p = trang(null);
        assertEquals(50, p.tongSoTimThay());
        assertEquals(9, p.soTheTrenTrang());
    }

    @Test
    @DisplayName("PRD-02: Có 6 nút phân trang")
    void prd02_soTrang() {
        assertEquals(6, trang(null).soNutPhanTrang());
    }

    // PRD-03, PRD-04: bien tren cua phan trang (trang cuoi va trang vuot qua)
    @ParameterizedTest(name = "{0}: page={1} → {2} SP")
    @CsvSource({
        "PRD-03, 6, 5",
        "PRD-04, 7, 0"
    })
    void prd03_04_bienTrenPhanTrang(String maTC, int page, int soMongDoi) {
        ProductListPage p = trang("?page=" + page);
        assertFalse(laTrangLoiHeThong(), "Khong duoc loi he thong");
        assertEquals(soMongDoi, p.soTheTrenTrang());
    }

    // PRD-05, PRD-06: bien duoi khong hop le -> phai hien nhu trang 1, khong loi
    @ParameterizedTest(name = "{0}: page={1} → như trang 1")
    @CsvSource({
        "PRD-05, 0",
        "PRD-06, -1"
    })
    void prd05_06_bienDuoiPhanTrang(String maTC, int page) {
        trang("?page=" + page);
        assertFalse(laTrangLoiHeThong(), "page=" + page + " khong duoc gay loi he thong");
        assertEquals(9, new ProductListPage(driver).soTheTrenTrang());
    }

    @Test
    @DisplayName("PRD-07: Tìm 'Winner' → 2 SP đều chứa Winner")
    void prd07_timCoKetQua() {
        ProductListPage p = trang(null);
        p.loc("Winner", null, null, null);
        assertEquals(2, p.tongSoTimThay());
        for (String ten : p.danhSachTen()) {
            assertTrue(ten.contains("Winner"), "SP khong chua Winner: " + ten);
        }
    }

    @Test
    @DisplayName("PRD-08: Tìm không dấu 'xuc xich' vẫn ra kết quả")
    void prd08_khongDau() {
        ProductListPage p = trang(null);
        p.loc("xuc xich", null, null, null);
        assertTrue(p.tongSoTimThay() > 0, "Tim khong dau phai co ket qua");
    }

    @Test
    @DisplayName("PRD-09: Tìm 'pizza' → 0 SP")
    void prd09_khongCoKetQua() {
        ProductListPage p = trang(null);
        p.loc("pizza", null, null, null);
        assertEquals(0, p.tongSoTimThay());
    }

    @Test
    @DisplayName("PRD-10: Tìm chuỗi rỗng → 50 SP")
    void prd10_chuoiRong() {
        ProductListPage p = trang(null);
        p.loc("", null, null, null);
        assertEquals(50, p.tongSoTimThay());
    }

    // PRD-11, 12, 13: loc theo danh muc / thuong hieu / ket hop (bang quyet dinh 2 dieu kien)
    @ParameterizedTest(name = "{0}: danh mục={1}, hãng={2} → {3} SP")
    @CsvSource(value = {
        "PRD-11 | Xúc xích Cocktail | -        | 22",
        "PRD-12 | -                 | Ponnie   | 10",
        "PRD-13 | Xúc xích Cocktail | LC Foods | 6"
    }, delimiter = '|')
    void prd11_13_loc(String maTC, String danhMuc, String hang, int soMongDoi) {
        ProductListPage p = trang(null);
        String dm = danhMuc.equals("-") ? null : danhMuc;
        String th = hang.equals("-") ? null : hang;
        p.loc(null, dm, th, null);
        assertEquals(soMongDoi, p.tongSoTimThay());
        for (String pl : p.danhSachPhanLoai()) {
            if (dm != null) {
                assertTrue(pl.contains(dm), "Sai danh muc: " + pl);
            }
            if (th != null) {
                assertTrue(pl.startsWith(th), "Sai thuong hieu: " + pl);
            }
        }
    }

    // PRD-14, 15: sap xep gia
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
        "PRD-14, Giá tăng dần",
        "PRD-15, Giá giảm dần"
    })
    void prd14_15_sapXep(String maTC, String cachSap) {
        ProductListPage p = trang(null);
        p.loc(null, null, null, cachSap);
        List<Long> gia = p.danhSachGia();
        assertTrue(gia.size() > 1);
        for (int i = 1; i < gia.size(); i++) {
            if (cachSap.contains("tăng")) {
                assertTrue(gia.get(i - 1) <= gia.get(i), "Gia khong tang dan: " + gia);
            } else {
                assertTrue(gia.get(i - 1) >= gia.get(i), "Gia khong giam dan: " + gia);
            }
        }
    }

    @Test
    @DisplayName("PRD-16: Tìm chuỗi <script> không thực thi (XSS)")
    void prd16_xss() {
        ProductListPage p = trang(null);
        p.loc("<script>alert(1)</script>", null, null, null);
        assertFalse(coHopThoaiAlert(), "Khong duoc bat hop thoai alert");
        assertFalse(laTrangLoiHeThong());
    }
}