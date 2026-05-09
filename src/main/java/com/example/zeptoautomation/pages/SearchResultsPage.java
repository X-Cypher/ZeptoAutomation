package com.example.zeptoautomation.pages;

import com.example.zeptoautomation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Search results page on zepto.com/search.
 *
 * Selectors carry multiple fallbacks because Zepto's React CSS modules produce
 * hashed class names that can change on any deployment.  After your first real
 * run, open DevTools, inspect a product card, and replace the @FindBy values
 * with the stable data-testid or aria attributes you find there.
 */
public class SearchResultsPage extends BasePage {

    // ── Product cards ─────────────────────────────────────────────────────────

    /**
     * DOM confirmed: product links are <a href="/pn/..."> — no data-testid on cards.
     */
    @FindBy(css = "a[href^='/pn/']")
    private List<WebElement> productCards;

    /**
     * DOM confirmed: product info is in the text of <a href="/pn/..."> links.
     * The link text format is like: "ADD ₹24\nProduct Name\n..."
     */
    @FindBy(css = "a[href^='/pn/']")
    private List<WebElement> productNameElements;

    /**
     * DOM confirmed: ADD buttons have NO data-testid/aria-label.
     * They are identified only by their text "ADD" and type="submit".
     */
    @FindBy(xpath = "//button[normalize-space(text())='ADD'] | //button[normalize-space(.)='ADD']")
    private List<WebElement> addButtons;

    // ─────────────────────────────────────────────────────────────────────────

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Wait up to 20 s for results to appear, then return all visible product names.
     * Falls back to collecting all non-empty text from <h3>/<h4> elements if the
     * primary selector returns nothing.
     */
    public List<String> getProductNames() {
        // DOM confirmed: products appear as <a href="/pn/..."> links
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href^='/pn/']")));
        } catch (Exception ignored) {
            System.out.println("Timed out waiting for product links — returning empty list.");
            return Collections.emptyList();
        }

        // Link text is multi-line: first non-"ADD" line that isn't a price is the product name
        List<String> names = productNameElements.stream()
                .map(el -> {
                    String raw = el.getText().trim();
                    // Strip leading "ADD" and price tokens, return the rest as product name
                    String[] lines = raw.split("\\n");
                    for (String line : lines) {
                        String trimmed = line.trim();
                        if (!trimmed.isEmpty() && !trimmed.equals("ADD") && !trimmed.startsWith("₹")) {
                            return trimmed;
                        }
                    }
                    return raw;
                })
                .filter(t -> !t.isBlank())
                .collect(Collectors.toList());

        if (names.isEmpty()) {
            System.out.println("No product names found. Current URL: " + driver.getCurrentUrl());
        }

        return names;
    }

    /**
     * Click the "Add" button on the first visible product card.
     * If @FindBy selectors return nothing, falls back to a JS-based click on
     * the first button inside any product-looking container.
     */
    public SearchResultsPage addFirstProductToCart() {
        // Wait for ADD buttons to appear (they load after products render)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//button[normalize-space(text())='ADD' or normalize-space(.)='ADD']")));
        } catch (Exception ignored) {
            System.out.println("Waiting for ADD buttons timed out — trying JS fallback.");
        }

        if (!addButtons.isEmpty()) {
            click(addButtons.get(0));
            return this;
        }

        // JS fallback: find button whose trimmed text is exactly "ADD"
        System.out.println("XPath ADD selector returned 0 buttons — trying JS fallback.");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement btn = (WebElement) js.executeScript(
                "return Array.from(document.querySelectorAll('button'))" +
                ".find(b => b.innerText.trim() === 'ADD');"
        );
        if (btn == null) {
            throw new IllegalStateException("No ADD button found on the search results page.");
        }
        js.executeScript("arguments[0].click();", btn);
        return this;
    }

    /**
     * Find a product whose link text contains productName (case-insensitive) and add it.
     * Clicks the ADD button that is closest to the matching product link.
     */
    public SearchResultsPage addProductByName(String productName) {
        List<WebElement> links = driver.findElements(By.cssSelector("a[href^='/pn/']"));
        for (WebElement link : links) {
            if (link.getText().toLowerCase().contains(productName.toLowerCase())) {
                // Find the nearest ADD button by JS traversal from the product container
                JavascriptExecutor js = (JavascriptExecutor) driver;
                WebElement btn = (WebElement) js.executeScript(
                        "var el = arguments[0];" +
                        "var container = el.closest('li,div[class],section') || el.parentElement;" +
                        "return container ? Array.from(container.querySelectorAll('button'))" +
                        "  .find(b => b.innerText.trim() === 'ADD') : null;",
                        link
                );
                if (btn != null) {
                    js.executeScript("arguments[0].click();", btn);
                    return this;
                }
            }
        }
        throw new IllegalArgumentException("Product not found in search results: " + productName);
    }

    public int getProductCount() {
        return productCards.size();
    }
}
