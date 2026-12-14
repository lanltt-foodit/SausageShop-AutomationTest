package com.lanltt.sausageshoptest.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object: trang Gio hang /Cart
 * @author Lan LTT
 */
public class CartPage {

    private final WebDriver driver;

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    public CartPage mo(String baseUrl) {
        driver.get(baseUrl + "/Cart");
        return this;
    }

    public List<WebElement> cacDong() {
        return driver.findElements(By.cssSelector("table tbody tr"));
    }

    public int soDong() {
        return cacDong().size();
    }

    public boolean gioTrong() {
        return driver.getPageSource().contains("Giỏ hàng trống");
    }

    // So luong cua dong thu i (bat dau tu 0)
    public int soLuong(int i) {
        String t = cacDong().get(i).findElement(By.cssSelector("td form span")).getText();
        return Integer.parseInt(t.trim());
    }

    // Thanh tien cua dong thu i, vd "70,000đ" -> 70000
    public long thanhTien(int i) {
        String t = cacDong().get(i).findElement(By.cssSelector("td.price")).getText();
        return Long.parseLong(t.replaceAll("[^0-9-]", ""));
    }

    public long tongCong() {
        String t = driver.findElement(By.cssSelector("tfoot .price")).getText();
        return Long.parseLong(t.replaceAll("[^0-9-]", ""));
    }

    // Nut "-" (vi tri 0) va "+" (vi tri 1) cua dong thu i
    public WebElement nutGiam(int i) {
        return cacDong().get(i).findElements(By.cssSelector("button[name='qty']")).get(0);
    }

    public WebElement nutTang(int i) {
        return cacDong().get(i).findElements(By.cssSelector("button[name='qty']")).get(1);
    }

    public WebElement nutXoa(int productId) {
        return driver.findElement(By.cssSelector("a[href='/Cart/Remove/" + productId + "']"));
    }

    // So tren huy hieu gio hang o menu
    public int soTrenHuyHieu() {
        String t = driver.findElement(By.cssSelector(".cart-badge .badge")).getText();
        return Integer.parseInt(t.trim());
    }
}