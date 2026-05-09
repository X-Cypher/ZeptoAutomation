package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.pages.CartPage;
import com.example.zeptoautomation.pages.CheckoutPage;
import com.example.zeptoautomation.pages.LoginPage;
import com.example.zeptoautomation.pages.OtpPage;
import com.example.zeptoautomation.pages.SearchResultsPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Full end-to-end flow:
 *   Login with OTP → Search "nandini milk" → Add to cart → Proceed to checkout
 *
 * Run with:  mvn test -Dtest=LoginToCheckoutTest
 *
 * When the OTP screen appears in the browser, enter the SMS code there.
 * You have 90 seconds. Replace MOBILE_NUMBER with your own number before running.
 */
public class LoginToCheckoutTest extends BaseTest {

    private static final String MOBILE_NUMBER = "9770030060"; // <-- your number here
    private static final String PRODUCT_QUERY = "nandini milk";

    @Test
    void testLoginSearchAddToCartAndCheckout() {

        // ── Step 1: Login ────────────────────────────────────────────────────
        System.out.println("\n>>> STEP 1: Login");
        LoginPage loginPage = homePage.clickLogin();
        OtpPage otpPage = loginPage.login(MOBILE_NUMBER);
        otpPage.waitForOtpScreen();

        // Browser window will show the OTP input — enter the SMS code there
        homePage = otpPage.waitForManualOtpEntry();

        System.out.println("Logged in. Current URL: " + driver.getCurrentUrl());

        // ── Step 2: Search for Nandini Milk ──────────────────────────────────
        System.out.println("\n>>> STEP 2: Searching for '" + PRODUCT_QUERY + "'");
        SearchResultsPage resultsPage = homePage.search(PRODUCT_QUERY);

        List<String> productNames = resultsPage.getProductNames();
        System.out.println("Products found:");
        productNames.forEach(n -> System.out.println("  - " + n));
        assertFalse(productNames.isEmpty(), "Search results for '" + PRODUCT_QUERY + "' must not be empty.");

        // ── Step 3: Add first matching product to cart ───────────────────────
        System.out.println("\n>>> STEP 3: Adding first result to cart");
        resultsPage.addFirstProductToCart();
        System.out.println("ADD button clicked.");

        // ── Step 4: Open cart ────────────────────────────────────────────────
        System.out.println("\n>>> STEP 4: Opening cart");
        CartPage cartPage = homePage.goToCart();

        List<String> cartItems = cartPage.getCartItemNames();
        System.out.println("Items in cart:");
        cartItems.forEach(i -> System.out.println("  - " + i));
        assertFalse(cartPage.isCartEmpty(), "Cart must not be empty after adding a product.");

        // ── Step 5: Proceed to checkout ──────────────────────────────────────
        System.out.println("\n>>> STEP 5: Proceeding to checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        boolean loaded = checkoutPage.verifyCheckoutPageLoaded();
        System.out.println("Checkout URL: " + checkoutPage.getCurrentUrl());
        assertTrue(loaded, "Checkout page must load after clicking the proceed button.");

        System.out.println("\n>>> FULL FLOW PASSED");
    }
}
