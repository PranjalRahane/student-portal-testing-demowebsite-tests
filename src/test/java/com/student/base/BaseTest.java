package com.student.base;

import com.student.listeners.TestListener;
import com.student.utils.Log;
import com.student.utils.StepLogger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Listeners(TestListener.class)
public class BaseTest {

    // Keep a reference so the log level is not garbage collected.
    // Hides the harmless "Unable to find CDP implementation" warnings.
    private static final Logger SELENIUM_LOG = Logger.getLogger("org.openqa.selenium");
    static {
        SELENIUM_LOG.setLevel(Level.SEVERE);
    }

    // Headless = Chrome runs in the background with no window (default).
    // To watch the browser: mvn clean test -Dheadless=false
    private static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "true"));

    protected WebDriver driver;
    protected static final String BASE_URL = "http://localhost:3000";

    @BeforeMethod
    public void setUp(Method method) {
        // Live progress: print which test case is starting (before the browser steps)
        Test t = method.getAnnotation(Test.class);
        String title = (t != null && !t.description().isEmpty()) ? t.description() : method.getName();
        Log.info(TestListener.nextHeader(title));
        Log.step("Starting Chrome browser (" + (HEADLESS ? "headless" : "visible") + ")");

        // Selenium Manager (built into Selenium 4.6+) downloads the right chromedriver automatically
        ChromeOptions options = new ChromeOptions();

        // Stop Chrome's password manager popups (e.g. "password found in a data breach"),
        // which block clicks on the page during tests.
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection,PasswordCheck",
                "--disable-save-password-bubble", "--disable-notifications");

        if (HEADLESS) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        // StepLogger prints each click / typing / page open in the terminal
        driver = new EventFiringDecorator<WebDriver>(new StepLogger()).decorate(new ChromeDriver(options));
        if (!HEADLESS) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get(BASE_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Used by the report listener to take a screenshot when a test fails. */
    public WebDriver getDriver() {
        return driver;
    }
}
