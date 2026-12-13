package com.lanltt.sausageshoptest.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object: trang Dang ky /Account/Register
 * @author Lan LTT
 */
public class RegisterPage {

    private final WebDriver driver;

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    public RegisterPage mo(String baseUrl) {
        driver.get(baseUrl + "/Account/Register");
        return this;
    }

    public WebElement o(String name) {
        return driver.findElement(By.name(name));
    }

    // Dien form; truyen null de bo trong o do
    public void dangKy(String hoTen, String email, String matKhau, String sdt, String diaChi) {
        nhap("fullName", hoTen);
        nhap("email", email);
        nhap("password", matKhau);
        nhap("phone", sdt);
        nhap("address", diaChi);
        WebElement nut = driver.findElement(By.cssSelector("form button[type=submit]"));
        nut.click();
        try {
            // Cho trang moi tai xong; neu trinh duyet chan form thi bo qua sau 3 giay
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.stalenessOf(nut));
        } catch (TimeoutException e) {
            // form khong gui duoc -> giu nguyen trang
        }
    }

    private void nhap(String name, String giaTri) {
        if (giaTri != null) {
            o(name).clear();
            o(name).sendKeys(giaTri);
        }
    }
}