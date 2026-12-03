package com.student.tests;

import com.student.base.BaseTest;
import com.student.pages.DashboardPage;
import com.student.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class DashboardTest extends BaseTest {

    private DashboardPage dashboard;

    /** Logs in as the demo student and makes sure course C101 starts as "not enrolled". */
    @BeforeMethod
    public void loginAndPrepare() {
        LoginPage login = new LoginPage(driver);
        login.login("student", "12345");
        login.waitForDashboard();
        dashboard = new DashboardPage(driver);
        if (dashboard.isEnrolled("C101")) {
            dashboard.drop("C101");
            dashboard.waitForButton("enroll-C101");
        }
    }

    @Test(priority = 1, groups = "Positive", description = "TC20 - Dashboard shows welcome message and profile")
    public void verifyWelcomeAndProfile() {
        Assert.assertEquals(dashboard.getWelcomeText(), "Welcome, Demo Student");
        Assert.assertEquals(dashboard.getProfileText(), "student@example.com | student");
    }

    @Test(priority = 2, groups = "Positive", description = "TC21 - Course table lists all 4 courses")
    public void verifyCourseList() {
        Assert.assertEquals(dashboard.getCourseCount(), 4);
    }

    @Test(priority = 3, groups = "Positive", description = "TC22 - Enrolling in a course works")
    public void enrollInCourse() {
        dashboard.enroll("C101");
        dashboard.waitForMessage("Enrolled successfully");
        dashboard.waitForButton("drop-C101");
        Assert.assertTrue(dashboard.isEnrolled("C101"));
    }

    @Test(priority = 4, groups = "Positive", description = "TC23 - Dropping an enrolled course works")
    public void dropCourse() {
        dashboard.enroll("C101");
        dashboard.waitForButton("drop-C101");
        dashboard.drop("C101");
        dashboard.waitForMessage("Course dropped");
        dashboard.waitForButton("enroll-C101");
        Assert.assertFalse(dashboard.isEnrolled("C101"));
    }

    @Test(priority = 5, groups = "Positive", description = "TC24 - Logout returns to login page and clears token")
    public void logoutWorks() {
        dashboard.logout();
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"));
        Assert.assertNull(dashboard.getStoredToken());
    }

    @Test(priority = 6, groups = "Security", description = "TC25 - Dashboard is blocked after logout")
    public void dashboardBlockedAfterLogout() {
        dashboard.logout();
        driver.get(BASE_URL + "/dashboard.html");
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("index.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"));
    }
}
