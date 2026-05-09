package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.pages.SearchResultsPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests that the Zepto search bar returns results for a known product query.
 *
 * No login is required for searching — the test runs straight from the home page.
 */
public class SearchTest extends BaseTest {

    @Test
    void testSearchForAmulMilk() {
        // Search for a common product available on Zepto
        SearchResultsPage resultsPage = homePage.search("Amul milk");

        // Collect all product names displayed in the results
        List<String> productNames = resultsPage.getProductNames();

        // Print them so the tester can verify manually as well
        System.out.println("Products found for 'Amul milk':");
        productNames.forEach(name -> System.out.println("  - " + name));

        // Assert that at least one result was returned
        assertFalse(productNames.isEmpty(), "Search results should not be empty for 'Amul milk'.");
    }
}
