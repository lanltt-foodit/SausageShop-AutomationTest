package com.lanltt.sausageshoptest.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object: trang danh sach san pham /Product (tim kiem, loc, sap xep, phan trang)
 * @author Lan LTT
 */
public class ProductListPage {

    private final WebDriver driver;
    private final By theSanPham = By.cssSelector(".col-md-9 .card");
    private final By giaSanPham = By.cssSelector(".col-md-9 .card .price");
    private final By tenSanPham = By.cssSelector(".col-md-9 .card .card-title");
    private final By dongPhanLoai = By.cssSelector(".col-md-9 .card small.text-muted");
    private final By nutTrang = By.cssSelector(".pagination .page-item");
    private final By tieuDeKetQua = By.cssSelector(".col-md-9 h5");

    public ProductListPage(WebDriver driver) {
        this.driver = driver;
    }

    public ProductListPage mo(String baseUrl, String query) {
        driver.get(baseUrl + "/Product" + (query == null ? "" : query));
        return this;
    }

    // Dien bo loc roi bam nut Loc. Truyen null de giu mac dinh
    public void loc(String tuKhoa, String danhMuc, String thuongHieu, String sapXep) {
        WebElement oTim = driver.findElement(By.name("search"));
        oTim.clear();
        if (tuKhoa != null) {
            oTim.sendKeys(tuKhoa);
        }
        if (danhMuc != null) {
            new Select(driver.findElement(By.name("categoryId"))).selectByVisibleText(danhMuc);
        }
        if (thuongHieu != null) {
            new Select(driver.findElement(By.name("brandId"))).selectByVisibleText(thuongHieu);
        }
        if (sapXep != null) {
            new Select(driver.findElement(By.name("sort"))).selectByVisibleText(sapXep);
        }
        WebElement nut = driver.findElement(By.cssSelector("form[action='/Product'] button[type=submit]"));
        nut.click();
        try {
            // Cho trang ket qua tai xong
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(nut));
        } catch (TimeoutException e) {
            // trang khong tai lai
        }
    }

    // So san pham theo dong "Tim thay N san pham"
    public int tongSoTimThay() {
        String t = driver.findElement(tieuDeKetQua).getText();
        return Integer.parseInt(t.replaceAll("[^0-9]", ""));
    }

    public int soTheTrenTrang() {
        return driver.findElements(theSanPham).size();
    }

    public int soNutPhanTrang() {
        return driver.findElements(nutTrang).size();
    }

    public List<Long> danhSachGia() {
        List<Long> ds = new ArrayList<>();
        for (WebElement e : driver.findElements(giaSanPham)) {
            ds.add(Long.parseLong(e.getText().replaceAll("[^0-9]", "")));
        }
        return ds;
    }

    public List<String> danhSachTen() {
        List<String> ds = new ArrayList<>();
        for (WebElement e : driver.findElements(tenSanPham)) {
            ds.add(e.getText());
        }
        return ds;
    }

    // Dong "Thuong hieu · Danh muc" tren moi the
    public List<String> danhSachPhanLoai() {
        List<String> ds = new ArrayList<>();
        for (WebElement e : driver.findElements(dongPhanLoai)) {
            ds.add(e.getText());
        }
        return ds;
    }

    // Bam nut gio hang cua san pham dau tien tren trang
    public void bamThemGioSanPhamDau() {
        driver.findElement(By.cssSelector(".col-md-9 a[href^='/Cart/Add/']")).click();
    }
}