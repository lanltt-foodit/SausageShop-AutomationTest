package com.lanltt.sausageshoptest.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object: trang Dang nhap /Account/Login
 * @author Lan LTT
 */
public class LoginPage {

    private final WebDriver driver;
    private final By oEmail = By.name("email");
    private final By oMatKhau = By.name("password");
    private final By nutDangNhap = By.cssSelector("form button[type=submit]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage mo(String baseUrl) {
        driver.get(baseUrl + "/Account/Login");
        return this;
    }

    public void dangNhap(String email, String matKhau) {
        driver.findElement(oEmail).clear();
        driver.findElement(oEmail).sendKeys(email);
        driver.findElement(oMatKhau).clear();
        driver.findElement(oMatKhau).sendKeys(matKhau);
        WebElement nut = driver.findElement(nutDangNhap);
        nut.click();
        choTrangMoi(nut);
    }

    // Cho trang cu bien mat (form da gui, trang moi da tai). Neu trinh duyet chan form thi bo qua sau 3 giay
    private void choTrangMoi(WebElement nutCu) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.stalenessOf(nutCu));
        } catch (TimeoutException e) {
            // form khong gui duoc (vd o required bi bo trong) -> giu nguyen trang
        }
    }

    public WebElement oEmail() {
        return driver.findElement(oEmail);
    }

    public WebElement oMatKhau() {
        return driver.findElement(oMatKhau);
    }
}