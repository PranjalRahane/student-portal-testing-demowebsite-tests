package com.student.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.id("loginBtn");
    private final By message = By.id("message");
    private final By registerLink = By.id("registerLink");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void enterUsername(String value) {
        driver.findElement(username).clear();
        driver.findElement(username).sendKeys(value);
    }

    public void enterPassword(String value) {
        driver.findElement(password).clear();
        driver.findElement(password).sendKeys(value);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void login(String user, String pass) {
        enterUsername(user);
        enterPassword(pass);
        clickLogin();
    }

    /** Waits until the message paragraph has text, then returns it. */
    public String getMessage() {
        wait.until(d -> !d.findElement(message).getText().isEmpty());
        return driver.findElement(message).getText();
    }

    public void waitForDashboard() {
        wait.until(ExpectedConditions.urlContains("dashboard.html"));
    }

    public void clickRegisterLink() {
        driver.findElement(registerLink).click();
    }

    public boolean isLoginFormDisplayed() {
        return driver.findElement(username).isDisplayed()
                && driver.findElement(password).isDisplayed()
                && driver.findElement(loginButton).isDisplayed();
    }
}
