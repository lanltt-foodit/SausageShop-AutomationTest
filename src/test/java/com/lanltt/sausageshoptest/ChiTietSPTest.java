package com.lanltt.sausageshoptest;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M4 Chi tiet SP - DET-01, DET-02, DET-05 (tu dong). DET-03, DET-04 kiem tra thu cong.
 * @author Lan LTT
 */
@DisplayName("M4 Chi tiết SP")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class ChiTietSPTest extends BaseTest {

    @Test
    @DisplayName("DET-01: Chi tiết SP 1 đúng tên và giá")
    void det01_dungThongTin() {
        mo("/Product/Detail/1");
        assertEquals("CP Xúc Xích Winner", driver.findElement(By.cssSelector("h2")).getText());
        assertEquals(35000, soTien(driver.findElement(By.cssSelector("h3.text-danger")).getText()));
    }

    @Test
    @DisplayName("DET-02: SP liên quan ≤ 4, không chứa chính nó")
    void det02_lienQuan() {
        mo("/Product/Detail/1");
        List<WebElement> lienQuan = driver.findElements(By.cssSelector(".col-md-3 .card a[href^='/Product/Detail/']"));
        assertTrue(lienQuan.size() <= 4, "Toi da 4 SP lien quan");
        for (WebElement a : lienQuan) {
            assertNotEquals("/Product/Detail/1", a.getDomAttribute("href"), "Khong duoc chua chinh SP 1");
        }
    }

    @Test
    @DisplayName("DET-05: Hiển thị tồn kho SP 23 = 80")
    void det05_tonKho() {
        mo("/Product/Detail/23");
        assertTrue(driver.getPageSource().contains("80 sản phẩm"));
    }
}