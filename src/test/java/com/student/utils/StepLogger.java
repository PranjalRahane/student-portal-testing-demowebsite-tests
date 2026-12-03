package com.student.utils;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Prints every browser action in the terminal while the test runs,
 * so you can follow what is happening even in headless mode (no Chrome window).
 * Attached to the driver in BaseTest - no changes needed in page classes.
 */
public class StepLogger implements WebDriverListener {

    @Override
    public void beforeGet(WebDriver driver, String url) {
        Log.step("Opening page: " + url);
    }

    @Override
    public void beforeClick(WebElement element) {
        Log.step("Clicking " + name(element));
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        String target = name(element);
        String typed = target.toLowerCase().contains("password") ? "********" : String.join("", keysToSend);
        Log.step("Typing '" + typed + "' into " + target);
    }

    /** Immediate error line. Normal "element not found yet" retries during waits are ignored. */
    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        Throwable cause = e.getCause();
        if (cause instanceof NoSuchElementException || cause instanceof StaleElementReferenceException) {
            return;
        }
        String msg = cause == null ? String.valueOf(e) : String.valueOf(cause.getMessage());
        Log.error(method.getName() + " -> " + msg.split("\\R")[0]);
    }

    private static String name(WebElement element) {
        try {
            String id = element.getAttribute("id");
            if (id != null && !id.isEmpty()) {
                return "[" + id + "]";
            }
            String text = element.getText();
            return (text == null || text.isEmpty()) ? element.getTagName() : "'" + text + "'";
        } catch (Exception ex) {
            return "element";
        }
    }
}
