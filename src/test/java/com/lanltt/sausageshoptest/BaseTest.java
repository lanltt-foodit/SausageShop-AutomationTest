package com.lanltt.sausageshoptest;

import com.lanltt.sausageshoptest.pages.LoginPage;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lop cha cho moi test Selenium: mo/dong Chrome, cac ham dung chung.
 * Yeu cau: web dang chay tai http://localhost:5000
 * @author Lan LTT
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "http://localhost:5000";
    protected static final String ADMIN_EMAIL = "admin@sausageshop.vn";
    protected static final String KH_EMAIL = "khachhang1@gmail.com";
    protected static final String MAT_KHAU = "123456";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    public void moTrinhDuyet() {
        ChromeOptions opt = new ChromeOptions();
        opt.addArguments("--start-maximized");
        opt.addArguments("--disable-search-engine-choice-screen");
        // Tat trinh quan ly mat khau va canh bao "mat khau bi lo" cua Chrome
        // (mat khau test 123456 lam Chrome bat hop thoai, chan thao tac tren trang)
        opt.addArguments("--disable-features=PasswordLeakDetection");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        opt.setExperimentalOption("prefs", prefs);
        driver = new ChromeDriver(opt);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void dongTrinhDuyet() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Mo 1 duong dan tuong doi, vd: mo("/Account/Login")
    protected void mo(String path) {
        driver.get(BASE_URL + path);
    }

    // Email duy nhat theo thoi gian, tranh trung du lieu giua cac lan chay
    protected String emailMoi() {
        return "auto" + System.currentTimeMillis() + "@test.vn";
    }

    // Dang nhap nhanh qua form
    protected void dangNhap(String email, String matKhau) {
        mo("/Account/Login");
        new LoginPage(driver).dangNhap(email, matKhau);
    }

    // Bam vao phan tu roi cho trang moi tai xong
    protected void bamVaCho(WebElement e) {
        e.click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(e));
        } catch (TimeoutException ex) {
            // trang khong tai lai
        }
    }

    // Bam bang JavaScript (khong bi hop thoai/lop phu chan)
    protected void bamJs(WebElement e) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", e);
    }

    // Chu tren thanh menu tren cung
    protected String chuMenu() {
        return driver.findElement(By.cssSelector("nav")).getText();
    }

    // Kiem tra o nhap co bi trinh duyet danh dau khong hop le (thuoc tinh required, type=email...)
    protected boolean oNhapKhongHopLe(WebElement e) {
        Object valid = ((JavascriptExecutor) driver).executeScript("return arguments[0].validity.valid;", e);
        return Boolean.FALSE.equals(valid);
    }

    // Lay noi dung thong bao loi mau do (alert-danger), rong neu khong co
    protected String thongBaoLoi() {
        var ds = driver.findElements(By.cssSelector(".alert-danger"));
        return ds.isEmpty() ? "" : ds.get(0).getText().trim();
    }

    // Nhan biet trang loi he thong (500 / trang Error)
    protected boolean laTrangLoiHeThong() {
        String t = driver.getTitle() == null ? "" : driver.getTitle();
        String src = driver.getPageSource();
        return t.isEmpty() || t.startsWith("Error") || t.equals("localhost")
                || src.contains("An error occurred") || src.contains("HTTP ERROR 500");
    }

    // Doi chuoi tien "70,000đ" / "70.000đ" thanh so 70000
    protected long soTien(String s) {
        String chuSo = s.replaceAll("[^0-9-]", "");
        return chuSo.isEmpty() ? 0 : Long.parseLong(chuSo);
    }

    // Dang nhap bang tai khoan khach hang 1
    protected void dangNhapKhachHang() {
        dangNhap(KH_EMAIL, MAT_KHAU);
    }

    // Kiem tra co hop thoai alert cua JavaScript dang mo khong
    protected boolean coHopThoaiAlert() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            return false;
        }
    }

    // Chuoi lap lai n lan, dung cho kiem tra bien do dai
    protected String chuoi(char c, int n) {
        return String.valueOf(c).repeat(n);
    }
}