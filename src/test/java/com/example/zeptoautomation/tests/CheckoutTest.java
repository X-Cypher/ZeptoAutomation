package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.pages.CartPage;
import com.example.zeptoautomation.pages.CheckoutPage;
import com.example.zeptoautomation.pages.SearchResultsPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the full "Search → Add to Cart → Checkout" flow.
 *
 * Prerequisites:
 *  - You must be logged in for the checkout page to load.
 *    Run LoginTest first, or modify this test to call the login flow
 *    before searching.
 *  - A delivery address must be set on the account.
 */
public class CheckoutTest extends BaseTest {

    @Test
    void testProceedToCheckout() {
        // Step 1: Search and add a product to the cart
        SearchResultsPage resultsPage = homePage.search("eggs");
        resultsPage.addFirstProductToCart();

        // Step 2: Go to the cart
        CartPage cartPage = homePage.goToCart();

        // Step 3: Click "Proceed to Checkout"
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        // Step 4: Verify the checkout page loaded
        boolean loaded = checkoutPage.verifyCheckoutPageLoaded();

        System.out.println("Checkout URL: " + checkoutPage.getCurrentUrl());
        assertTrue(loaded, "Checkout page should load after clicking 'Proceed to Checkout'.");
    }
}
