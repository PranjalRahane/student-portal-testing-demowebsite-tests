package com.student.tests;

import com.student.base.BaseTest;
import com.student.pages.LoginPage;
import com.student.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class RegisterTest extends BaseTest {

    private RegisterPage page;

    // Runs after BaseTest.setUp() because superclass @BeforeMethod methods run first
    @BeforeMethod
    public void openRegisterPage() {
        driver.get(BASE_URL + "/register.html");
        page = new RegisterPage(driver);
    }

    @Test(priority = 1, groups = "UI", description = "TC11 - Register page loads with correct title")
    public void verifyRegisterPageTitle() {
        Assert.assertEquals(driver.getTitle(), "Student Registration");
    }

    @Test(priority = 2, groups = "Positive", description = "TC12 - Valid registration succeeds and new user can log in")
    public void registerWithValidData() {
        long t = System.currentTimeMillis();
        String user = "user" + t;
        page.register("Test User", "u" + t + "@example.com", user, "pass123");
        Assert.assertEquals(page.getMessage(), "Registration successful");
        page.waitForLoginPage();

        LoginPage login = new LoginPage(driver);
        login.login(user, "pass123");
        Assert.assertEquals(login.getMessage(), "Login Successful");
    }

    @Test(priority = 3, groups = "Negative", description = "TC13 - All fields empty shows error")
    public void registerWithEmptyFields() {
        page.clickRegister();
        Assert.assertEquals(page.getMessage(), "All fields are required");
    }

    @Test(priority = 4, groups = "Negative", description = "TC14 - Invalid email format is rejected")
    public void registerWithInvalidEmail() {
        page.register("Test User", "not-an-email", "user" + System.currentTimeMillis(), "pass123");
        Assert.assertEquals(page.getMessage(), "Invalid email address");
    }

    @Test(priority = 5, groups = "Boundary", description = "TC15 - Password of 4 characters (below minimum) is rejected")
    public void registerWithPasswordBelowMinimum() {
        long t = System.currentTimeMillis();
        page.register("Test User", "u" + t + "@example.com", "user" + t, "1234");
        Assert.assertEquals(page.getMessage(), "Password must be at least 5 characters");
    }

    @Test(priority = 6, groups = "Boundary", description = "TC16 - Password of exactly 5 characters (minimum) is accepted")
    public void registerWithPasswordAtMinimum() {
        long t = System.currentTimeMillis();
        page.register("Test User", "u" + t + "@example.com", "user" + t, "12345");
        Assert.assertEquals(page.getMessage(), "Registration successful");
    }

    @Test(priority = 7, groups = "Negative", description = "TC17 - Existing username is rejected")
    public void registerWithExistingUsername() {
        page.register("Demo Student", "new" + System.currentTimeMillis() + "@example.com", "student", "pass123");
        Assert.assertEquals(page.getMessage(), "Username or email already exists");
    }

    @Test(priority = 8, groups = "Negative", description = "TC18 - Existing email is rejected")
    public void registerWithExistingEmail() {
        page.register("Demo Student", "student@example.com", "user" + System.currentTimeMillis(), "pass123");
        Assert.assertEquals(page.getMessage(), "Username or email already exists");
    }

    @Test(priority = 9, groups = "UI", description = "TC19 - Login link goes back to login page")
    public void loginLinkNavigates() {
        page.clickLoginLink();
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"));
    }
}
