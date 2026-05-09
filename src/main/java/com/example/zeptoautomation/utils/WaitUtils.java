package com.example.zeptoautomation.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Standalone explicit-wait helpers that can be used outside of a page object
 * (e.g. in test setup, teardown, or multi-page flows).
 */
public class WaitUtils {

    private static final int DEFAULT_TIMEOUT = 20;

    private WaitUtils() {
        // utility class
    }

    private static WebDriverWait wait(WebDriver driver, int seconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    /** Wait up to DEFAULT_TIMEOUT seconds for the element to be visible. */
    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOf(element));
    }

    /** Wait up to DEFAULT_TIMEOUT seconds for element located by the given By to be visible. */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait up to DEFAULT_TIMEOUT seconds for the element to be clickable. */
    public static WebElement waitForClickable(WebDriver driver, WebElement element) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    /** Wait up to DEFAULT_TIMEOUT seconds for element located by the given By to be clickable. */
    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Wait for the page URL to contain a specific fragment (useful after navigation). */
    public static boolean waitForUrlContains(WebDriver driver, String fragment) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.urlContains(fragment));
    }

    /** Wait for the page title to contain the expected text. */
    public static boolean waitForTitleContains(WebDriver driver, String titleFragment) {
        return wait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.titleContains(titleFragment));
    }

    /** Pause for a fixed number of seconds — use only when explicit waits cannot help. */
    public static void hardWait(int seconds) {
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
