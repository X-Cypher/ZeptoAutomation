package com.example.zeptoautomation.pages;

import com.example.zeptoautomation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Represents the Zepto home page (https://www.zepto.com).
 *
 * zeptonow.com → 301 redirect → zepto.com — we use the final URL directly.
 *
 * Search flow:
 *   The homepage search bar is a <a href="/search"> link, not an <input>.
 *   The real input lives on zepto.com/search, so search() navigates there first.
 */
public class HomePage extends BasePage {

    static final String BASE_URL = "https://www.zepto.com";

    // ── Login / Account ───────────────────────────────────────────────────────

    /** Login button — DOM confirmed: <span data-testid="login-btn"> inside header. */
    @FindBy(css = "span[data-testid='login-btn']")
    private WebElement loginLink;

    // ── Cart ──────────────────────────────────────────────────────────────────

    /** Cart button — DOM confirmed: <button data-testid="cart-btn" aria-label="Cart">. */
    @FindBy(css = "button[data-testid='cart-btn']")
    private WebElement cartIcon;

    // ─────────────────────────────────────────────────────────────────────────

    public HomePage(WebDriver driver) {
        super(driver);
    }

    /** Navigate the browser to the Zepto home page. */
    public HomePage open() {
        driver.get(BASE_URL);
        System.out.println("Opened: " + driver.getCurrentUrl() + " | Title: " + driver.getTitle());
        return this;
    }

    /** Click the login link in the header to open the login modal. */
    public LoginPage clickLogin() {
        click(loginLink);
        return new LoginPage(driver);
    }

    /**
     * Search for a product.
     *
     * Implementation notes:
     *  - Zepto's homepage search bar is a visual link (href="/search"), NOT an input.
     *  - We navigate directly to /search where a real <input> is rendered.
     *  - We use JavaScript querySelector as a fallback because the input's exact
     *    placeholder / aria-label / type can change between Zepto deployments.
     */
    public SearchResultsPage search(String query) {
        driver.navigate().to(BASE_URL + "/search");

        WebDriverWait searchWait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // DOM confirmed: <input type="text" placeholder="Search for over 5000 products" role="combobox">
        WebElement input;
        try {
            input = searchWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(
                            "input[role='combobox']," +
                            "input[placeholder*='Search' i]," +
                            "input[type='search']," +
                            "input[role='searchbox']"
                    )));
        } catch (Exception cssException) {
            // 2nd attempt: JS querySelector — finds the first visible text input on the page
            System.out.println("CSS selector miss on /search — falling back to JS querySelector.");
            input = searchWait.until(d -> {
                Object el = ((JavascriptExecutor) d).executeScript(
                        "return Array.from(document.querySelectorAll('input')).find(i => " +
                        "  i.type !== 'hidden' && i.type !== 'checkbox' && " +
                        "  i.type !== 'radio' && i.offsetParent !== null);"
                );
                return el instanceof WebElement ? (WebElement) el : null;
            });
        }

        input.click();
        input.clear();
        input.sendKeys(query);
        input.sendKeys(Keys.ENTER);

        return new SearchResultsPage(driver);
    }

    /**
     * Detect and dismiss Zepto's "Select Location" prompt so that search results
     * and "Add to cart" buttons become available.
     *
     * Flow:
     *  1. Look for any location-trigger element in the header (data-testid, aria-label, text).
     *  2. Click it to open the location picker modal.
     *  3. Enter the given pincode in the modal's input field.
     *  4. Wait up to 2 s for autocomplete suggestions, then click the first one.
     *     Falls back to pressing Enter if no suggestions appear.
     *  5. Pause 2 s for the page to reload with location applied.
     *
     * Safe to call even when location is already set — if no trigger is found the
     * method exits silently.
     */
    public HomePage handleLocationIfNeeded(String pincode) {
        System.out.println("Checking for location prompt...");
        WebDriverWait locationWait = new WebDriverWait(driver, Duration.ofSeconds(8));

        // Step 1 — find the location trigger (CSS variants first, then text-based XPath)
        WebElement trigger = null;

        // DOM confirmed: <button aria-label="Select Location"> and <h3 data-testid="user-address">
        String[] cssTriggers = {
            "button[aria-label='Select Location']",
            "[data-testid='user-address']",
            "button[aria-label*='location' i]",
            "[data-testid='location-selector']",
            "[data-testid='delivery-location']",
            "[data-testid*='location']",
            "[class*='LocationSelector']",
            "[class*='location-selector']"
        };
        for (String css : cssTriggers) {
            try {
                trigger = locationWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(css)));
                System.out.println("Location trigger found via CSS: " + css);
                break;
            } catch (Exception ignored) {}
        }

        if (trigger == null) {
            try {
                trigger = locationWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[normalize-space(text())='Select Location' or " +
                                 "normalize-space(text())='Select location' or " +
                                 "contains(normalize-space(text()),'Deliver to')]")));
                System.out.println("Location trigger found via XPath text match.");
            } catch (Exception ignored) {}
        }

        if (trigger == null) {
            System.out.println("No location prompt found — location may already be set.");
            return this;
        }

        trigger.click();

        // Step 2 — enter pincode in the modal input
        try {
            WebElement locationInput = locationWait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(
                            "input[placeholder*='pincode' i]," +
                            "input[placeholder*='pin code' i]," +
                            "input[placeholder*='PIN' i]," +
                            "input[placeholder*='area' i]," +
                            "input[placeholder*='locality' i]," +
                            "input[maxlength='6']," +
                            "input[inputmode='numeric'][maxlength]"
                    )));
            locationInput.sendKeys(pincode);

            // Step 3 — click first autocomplete suggestion or press Enter
            try {
                new WebDriverWait(driver, Duration.ofSeconds(2)).until(
                        ExpectedConditions.presenceOfElementLocated(By.cssSelector(
                                "[role='option'], [role='listbox'] li, " +
                                "[class*='suggestion'], [class*='option'], [data-testid*='suggestion']"
                        )));
                List<WebElement> suggestions = driver.findElements(By.cssSelector(
                        "[role='option'], [role='listbox'] li, " +
                        "[class*='suggestion'], [class*='option'], [data-testid*='suggestion']"
                ));
                if (!suggestions.isEmpty()) {
                    suggestions.get(0).click();
                    System.out.println("Clicked first location suggestion.");
                } else {
                    locationInput.sendKeys(Keys.ENTER);
                }
            } catch (Exception noSuggestion) {
                locationInput.sendKeys(Keys.ENTER);
            }

            // Step 4 — let the page reload with the new location applied
            Thread.sleep(2500);
            System.out.println("Location set to pincode " + pincode + ". URL: " + driver.getCurrentUrl());

        } catch (Exception e) {
            System.out.println("Could not complete location setup: " + e.getMessage());
            System.out.println("TIP: Set your delivery location manually in the browser if needed.");
        }

        return this;
    }

    /**
     * Navigate to the cart by clicking the header cart button.
     * DOM confirmed: <button data-testid="cart-btn" aria-label="Cart">
     * /cart URL returns 404 — do NOT fall back to direct URL navigation.
     */
    public CartPage goToCart() {
        try {
            click(cartIcon);
        } catch (Exception e) {
            // JS fallback — find the cart button by aria-label if @FindBy proxy is stale
            System.out.println("Cart icon click failed — using JS fallback.");
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var btn = document.querySelector(\"button[data-testid='cart-btn'],button[aria-label='Cart']\");" +
                    "if(btn) btn.click();"
            );
        }
        return new CartPage(driver);
    }
}
