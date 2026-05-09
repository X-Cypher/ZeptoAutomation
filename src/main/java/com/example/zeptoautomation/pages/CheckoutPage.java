package com.example.zeptoautomation.pages;

import com.example.zeptoautomation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Checkout / address + payment page on Zepto.
 *
 * NOTE: Update @FindBy locators after inspecting the live site.
 */
public class CheckoutPage extends BasePage {

    // ── Elements ──────────────────────────────────────────────────────────────

    /**
     * A heading or landmark element unique to the checkout page.
     * Used to verify that the page loaded successfully.
     */
    @FindBy(css = "[data-testid='checkout-page'], [data-testid='address-section'], [class*='checkout']")
    private WebElement checkoutContainer;

    // Fallback: look for "Delivery Address" heading via XPath
    @FindBy(xpath = "//*[contains(translate(text(), 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'), 'DELIVERY ADDRESS') or contains(translate(text(), 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'), 'CHECKOUT')]")
    private WebElement checkoutHeadingFallback;

    // ─────────────────────────────────────────────────────────────────────────

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Assert that the checkout page has loaded by waiting for its container.
     * Throws TimeoutException if the element does not appear within the default wait.
     *
     * @return true when the checkout page is confirmed visible
     */
    public boolean verifyCheckoutPageLoaded() {
        try {
            waitForVisible(checkoutContainer);
            System.out.println("Checkout page loaded successfully.");
            return true;
        } catch (Exception primaryException) {
            // Try the fallback locator before giving up
            try {
                waitForVisible(checkoutHeadingFallback);
                System.out.println("Checkout page loaded (detected via heading fallback).");
                return true;
            } catch (Exception fallbackException) {
                System.out.println("Checkout page could not be verified. Current URL: " + driver.getCurrentUrl());
                return false;
            }
        }
    }

    /** Returns the current page URL — useful for assertions in tests. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
