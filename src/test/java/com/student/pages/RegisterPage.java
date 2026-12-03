package com.student.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By fullName = By.id("fullName");
    private final By email = By.id("email");
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By registerButton = By.id("registerBtn");
    private final By message = By.id("message");
    private final By loginLink = By.id("loginLink");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void type(By locator, String value) {
        driver.findElement(locator).clear();
        driver.findElement(locator).sendKeys(value);
    }

    public void fillForm(String name, String mail, String user, String pass) {
        type(fullName, name);
        type(email, mail);
        type(username, user);
        type(password, pass);
    }

    public void clickRegister() {
        driver.findElement(registerButton).click();
    }

    public void register(String name, String mail, String user, String pass) {
        fillForm(name, mail, user, pass);
        clickRegister();
    }

    public String getMessage() {
        wait.until(d -> !d.findElement(message).getText().isEmpty());
        return driver.findElement(message).getText();
    }

    public void waitForLoginPage() {
        wait.until(ExpectedConditions.urlContains("index.html"));
    }

    public void clickLoginLink() {
        driver.findElement(loginLink).click();
    }
}
