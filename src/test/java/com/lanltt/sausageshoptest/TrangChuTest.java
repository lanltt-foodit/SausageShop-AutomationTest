package com.lanltt.sausageshoptest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * B1.4 - Test dau tien: kiem tra trang chu SausageShop mo duoc.
 * Yeu cau: web dang chay tai http://localhost:5000 (cua so run.bat dang mo)
 * @author Lan LTT
 */
public class TrangChuTest {

    private WebDriver driver;
    private static final String BASE_URL = "http://localhost:5000";

    @BeforeEach
    public void moTrinhDuyet() {
        // Selenium Manager tu tim va tai ChromeDriver dung phien ban Chrome
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @Test
    @DisplayName("SST-01: Mo trang chu, tieu de dung 'Trang chủ - Xúc Xích Shop'")
    public void testTieuDeTrangChu() {
        driver.get(BASE_URL);
        String tieuDe = driver.getTitle();
        System.out.println("Tieu de trang: " + tieuDe);
        assertEquals("Trang chủ - Xúc Xích Shop", tieuDe);
    }

    @AfterEach
    public void dongTrinhDuyet() {
        if (driver != null) {
            driver.quit();
        }
    }
}