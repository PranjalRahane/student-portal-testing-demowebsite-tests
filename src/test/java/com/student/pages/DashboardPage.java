package com.student.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DashboardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcome = By.id("welcome");
    private final By profile = By.id("profile");
    private final By message = By.id("message");
    private final By logoutButton = By.id("logoutBtn");
    private final By courseRows = By.cssSelector("#coursesTable tbody tr");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Waits until the user's data has been loaded from the server. */
    public String getWelcomeText() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(welcome, "Welcome,"));
        return driver.findElement(welcome).getText();
    }

    public String getProfileText() {
        getWelcomeText();
        return driver.findElement(profile).getText();
    }

    public int getCourseCount() {
        wait.until(d -> !d.findElements(courseRows).isEmpty());
        return driver.findElements(courseRows).size();
    }

    public boolean isEnrolled(String courseId) {
        getCourseCount();
        return !driver.findElements(By.id("drop-" + courseId)).isEmpty();
    }

    public void enroll(String courseId) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("enroll-" + courseId))).click();
    }

    public void drop(String courseId) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("drop-" + courseId))).click();
    }

    public void waitForButton(String id) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
    }

    public void waitForMessage(String expected) {
        wait.until(ExpectedConditions.textToBe(message, expected));
    }

    public void logout() {
        driver.findElement(logoutButton).click();
        wait.until(ExpectedConditions.urlContains("index.html"));
    }

    public String getStoredToken() {
        return (String) ((JavascriptExecutor) driver).executeScript("return localStorage.getItem('token');");
    }
}
