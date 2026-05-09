package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.pages.CartPage;
import com.example.zeptoautomation.pages.SearchResultsPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests the "Search → Add to Cart" flow.
 *
 * NOTE: Zepto may require you to set a delivery address before showing
 *       "Add" buttons. If the buttons are not visible, set your location
 *       first by interacting with the location prompt that appears on the
 *       home page.
 */
public class AddToCartTest extends BaseTest {

    @Test
    void testAddFirstSearchResultToCart() {
        // Step 1: Search for a product
        SearchResultsPage resultsPage = homePage.search("bread");

        // Step 2: Click "Add" on the first result
        resultsPage.addFirstProductToCart();

        // Step 3: Navigate to the cart to verify the item was added
        CartPage cartPage = homePage.goToCart();
        List<String> cartItems = cartPage.getCartItemNames();

        System.out.println("Items in cart:");
        cartItems.forEach(item -> System.out.println("  - " + item));

        assertFalse(cartPage.isCartEmpty(), "Cart should contain at least one item after adding a product.");
    }
}
