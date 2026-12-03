package com.student.tests;

import com.student.base.BaseTest;
import com.student.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class LoginTest extends BaseTest {

    @Test(priority = 1, groups = "UI", description = "TC01 - Login page loads with correct title and form")
    public void verifyLoginPageLoads() {
        Assert.assertEquals(driver.getTitle(), "Student Login");
        Assert.assertTrue(new LoginPage(driver).isLoginFormDisplayed());
    }

    @Test(priority = 2, groups = "Positive", description = "TC02 - Valid username and password redirects to dashboard")
    public void loginWithValidCredentials() {
        LoginPage page = new LoginPage(driver);
        page.login("student", "12345");
        Assert.assertEquals(page.getMessage(), "Login Successful");
        page.waitForDashboard();
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }

    @Test(priority = 3, groups = "Positive", description = "TC03 - Login with email instead of username")
    public void loginWithEmail() {
        LoginPage page = new LoginPage(driver);
        page.login("student@example.com", "12345");
        Assert.assertEquals(page.getMessage(), "Login Successful");
        page.waitForDashboard();
    }

    @Test(priority = 4, groups = "Negative", description = "TC04 - Empty username and password shows error")
    public void loginWithEmptyFields() {
        LoginPage page = new LoginPage(driver);
        page.clickLogin();
        Assert.assertEquals(page.getMessage(), "Please enter username and password");
    }

    @Test(priority = 5, groups = "Negative", description = "TC05 - Empty password shows error")
    public void loginWithEmptyPassword() {
        LoginPage page = new LoginPage(driver);
        page.enterUsername("student");
        page.clickLogin();
        Assert.assertEquals(page.getMessage(), "Please enter username and password");
    }

    @Test(priority = 6, groups = "Negative", description = "TC06 - Empty username shows error")
    public void loginWithEmptyUsername() {
        LoginPage page = new LoginPage(driver);
        page.enterPassword("12345");
        page.clickLogin();
        Assert.assertEquals(page.getMessage(), "Please enter username and password");
    }

    @Test(priority = 7, groups = "Negative", description = "TC07 - Wrong password shows invalid message")
    public void loginWithWrongPassword() {
        LoginPage page = new LoginPage(driver);
        page.login("student", "wrongpass");
        Assert.assertEquals(page.getMessage(), "Invalid username or password");
    }

    @Test(priority = 8, groups = "Negative", description = "TC08 - Unknown user shows invalid message")
    public void loginWithUnknownUser() {
        LoginPage page = new LoginPage(driver);
        page.login("nouser", "12345");
        Assert.assertEquals(page.getMessage(), "Invalid username or password");
    }

    @Test(priority = 9, groups = "Security", description = "TC09 - SQL injection style input is rejected")
    public void loginWithInjectionInput() {
        LoginPage page = new LoginPage(driver);
        page.login("' OR '1'='1", "' OR '1'='1");
        Assert.assertEquals(page.getMessage(), "Invalid username or password");
        Assert.assertFalse(driver.getCurrentUrl().contains("dashboard.html"));
    }

    @Test(priority = 10, groups = "Security", description = "TC10 - Dashboard is not reachable without login")
    public void dashboardRequiresLogin() {
        driver.get(BASE_URL + "/dashboard.html");
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("index.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"));
    }
}
