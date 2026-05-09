package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.base.DriverFactory;
import com.example.zeptoautomation.pages.HomePage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

/**
 * Parent class for all test classes.
 *
 * Responsibilities:
 *  - Start ChromeDriver before each test via DriverFactory.
 *  - Quit ChromeDriver after each test to release the browser.
 *  - Expose a pre-opened HomePage so individual tests can start immediately.
 */
public abstract class BaseTest {

    protected WebDriver driver;
    protected HomePage homePage;

    // Default pincode used when setting up delivery location (Connaught Place, Delhi)
    protected static final String DEFAULT_PINCODE = "110001";

    @BeforeEach
    void setUp() {
        driver = DriverFactory.getDriver();
        homePage = new HomePage(driver);
        homePage.open();
        // Zepto requires a delivery location before showing products or Add buttons
        homePage.handleLocationIfNeeded(DEFAULT_PINCODE);
    }

    @AfterEach
    void tearDown() {
        DriverFactory.quitDriver();
    }
}
