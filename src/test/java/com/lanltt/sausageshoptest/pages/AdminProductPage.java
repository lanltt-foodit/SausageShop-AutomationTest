package com.lanltt.sausageshoptest.pages;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object trang quan tri san pham: /AdminProduct, /Create, /Edit/{id}
 * @author Lan LTT
 */
public class AdminProductPage {

    private final WebDriver driver;
    private final String baseUrl;
    private final By cacDong = By.cssSelector("table tbody tr");

    public AdminProductPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public void moTrangThem() {
        driver.get(baseUrl + "/AdminProduct/Create");
    }

    public void moTrangSua(int id) {
        driver.get(baseUrl + "/AdminProduct/Edit/" + id);
    }

    // O nhap theo thuoc tinh name (Name, Price, Stock...)
    public WebElement o(String name) {
        return driver.findElement(By.name(name));
    }

    public void nhapTen(String ten) {
        o("Name").clear();
        if (ten != null) {
            o("Name").sendKeys(ten);
        }
    }

    public void nhapGia(String gia) {
        o("Price").clear();
        if (gia != null) {
            o("Price").sendKeys(gia);
        }
    }

    // Bo tick o "Dang ban" (IsActive)
    public void boTickHienThi() {
        WebElement cb = driver.findElement(By.id("isActive"));
        if (cb.isSelected()) {
            bamJs(cb);
        }
    }

    // Bam nut Luu (trang them) / Cap nhat (trang sua) roi cho trang moi
    public void bamLuu() {
        WebElement nut = driver.findElement(By.cssSelector("form[action^='/AdminProduct/'] button[type=submit]"));
        bamJs(nut);
        choTrangMoi(nut);
    }

    // Tim san pham theo ten tren trang quan tri
    public void timTheoTen(String ten) {
        driver.get(baseUrl + "/AdminProduct?search=" + URLEncoder.encode(ten, StandardCharsets.UTF_8));
    }

    public int soDong() {
        return driver.findElements(cacDong).size();
    }

    // Cot thu i (0 = #, 2 = Ten, 5 = Gia) cua dong dau tien
    private String cotDongDau(int i) {
        List<WebElement> o = driver.findElements(cacDong).get(0).findElements(By.tagName("td"));
        return o.get(i).getText().trim();
    }

    public int idDongDau() {
        return Integer.parseInt(cotDongDau(0));
    }

    public String tenDongDau() {
        return cotDongDau(2);
    }

    public String giaDongDau() {
        return cotDongDau(5);
    }

    // Kiem tra danh sach dang hien co san pham co id nay khong
    public boolean coSanPham(int id) {
        return !driver.findElements(By.cssSelector("a[href='/AdminProduct/Edit/" + id + "']")).isEmpty();
    }

    // Bam Xoa san pham theo id, dong y hop thoai xac nhan
    public void bamXoa(int id) {
        WebElement nut = driver.findElement(By.cssSelector("form[action='/AdminProduct/Delete/" + id + "'] button"));
        nut.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent()).accept();
        choTrangMoi(nut);
    }

    // Cuon toi phan tu roi bam bang JavaScript (tranh bi header/footer che nut)
    private void bamJs(WebElement e) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", e);
    }

    private void choTrangMoi(WebElement cu) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(cu));
        } catch (TimeoutException e) {
            // trang khong tai lai (form bi trinh duyet chan)
        }
    }
}