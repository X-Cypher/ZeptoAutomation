package com.example.zeptoautomation.pages;

import com.example.zeptoautomation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Cart drawer on Zepto.
 *
 * proceedToCheckout() handles the full flow:
 *   1. Click the initial proceed / "Add address" CTA in the cart.
 *   2. If an address-selection sheet appears, click the first saved address.
 *   3. Click the "Click to Pay" button that follows address selection.
 */
public class CartPage extends BasePage {

    @FindBy(css = "[data-testid='cart-item'], [data-testid*='cart-item'], [class*='cart-item'], [class*='cartItem']")
    private List<WebElement> cartItems;

    @FindBy(css = "[data-testid='cart-item-name'], [data-testid*='item-name'], [class*='item-name'], [class*='itemName']")
    private List<WebElement> itemNames;

    @FindBy(css = "[data-testid='total-amount'], [data-testid*='total'], [class*='totalAmount'], [class*='grand-total']")
    private WebElement totalAmount;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getCartItemNames() {
        if (!itemNames.isEmpty()) {
            waitForVisible(itemNames.get(0));
        }
        return itemNames.stream()
                .map(WebElement::getText)
                .filter(t -> !t.isBlank())
                .collect(Collectors.toList());
    }

    public String getTotalAmount() {
        return getText(totalAmount);
    }

    public boolean isCartEmpty() {
        try {
            String bodyText = driver.findElement(By.tagName("body")).getText().toLowerCase();
            if (bodyText.contains("cart is empty") || bodyText.contains("your cart is empty")) {
                return true;
            }
        } catch (Exception ignored) {}
        return cartItems.isEmpty();
    }

    /**
     * Full checkout flow from the cart:
     *   1. Click the proceed / "Add address to proceed" CTA.
     *   2. If an address-selection sheet appears, select the first saved address.
     *   3. Click "Click to Pay".
     */
    public CheckoutPage proceedToCheckout() {
        clickProceedCta();
        selectFirstAddressIfPrompted();
        clickPayButton();
        return new CheckoutPage(driver);
    }

    // ── private helpers ───────────────────────────────────────────────────────

    /** Click whichever proceed/checkout/add-address CTA is visible in the cart. */
    private void clickProceedCta() {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
        String[] labels = {"PROCEED", "ADD ADDRESS TO PROCEED", "CHECKOUT", "PLACE ORDER", "CONTINUE"};

        for (String label : labels) {
            try {
                WebElement btn = w.until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//button[contains(" +
                        "translate(normalize-space(.),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ')" +
                        ",'" + label + "')]")));
                btn.click();
                System.out.println("Proceed CTA clicked (matched: " + label + ").");
                return;
            } catch (Exception ignored) {}
        }

        // JS fallback: last button in cart area
        System.out.println("No labelled proceed button found — using JS fallback.");
        List<WebElement> allButtons = driver.findElements(By.tagName("button"));
        if (!allButtons.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", allButtons.get(allButtons.size() - 1));
        }
    }

    /**
     * If Zepto shows an address-selection sheet after clicking proceed,
     * select the first address using a real mouse interaction.
     *
     * A plain element.click() is not enough — Radix UI sheets require a genuine
     * pointer event sequence. We therefore:
     *   1. Scroll the address card into the viewport.
     *   2. Use Actions.moveToElement().click() to fire real mousedown/mouseup/click.
     *   3. Fall back to dispatching a native pointer event via JS if Actions also fails.
     */
    private void selectFirstAddressIfPrompted() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(8));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        WebElement firstAddress = null;

        // Primary: absolute XPath confirmed in browser DevTools
        try {
            firstAddress = shortWait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("/html/body/div[7]/div/div/div/div[2]/div[2]/div/div/div[1]")));
        } catch (Exception ignored) {}

        // Fallback: Radix sheet relative path
        if (firstAddress == null) {
            try {
                firstAddress = shortWait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[starts-with(@id,'radix-')]/div/div/div[2]/div[2]/div/div[1]")));
            } catch (Exception ignored) {}
        }

        if (firstAddress == null) {
            System.out.println("No address selection prompt detected — skipping.");
            return;
        }

        // 1. Scroll into view so the element is not obscured
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", firstAddress);
        try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }

        // 2. Real pointer interaction via Actions (fires mouseenter/mousemove/mousedown/mouseup/click)
        try {
            new Actions(driver).moveToElement(firstAddress).click().perform();
            System.out.println("First saved address selected (Actions click).");
            Thread.sleep(1200);
            return;
        } catch (Exception actionsEx) {
            System.out.println("Actions click failed: " + actionsEx.getMessage());
        }

        // 3. JS pointerdown + pointerup + click event dispatch as last resort
        js.executeScript(
                "var el = arguments[0];" +
                "['pointerdown','mousedown','pointerup','mouseup','click'].forEach(function(t){" +
                "  el.dispatchEvent(new MouseEvent(t,{bubbles:true,cancelable:true,view:window}));" +
                "});",
                firstAddress);
        System.out.println("First address selected (JS event dispatch fallback).");
        try { Thread.sleep(1200); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    /** Click the "Click to Pay" button that appears after address selection. */
    private void clickPayButton() {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Primary: absolute XPath confirmed in browser DevTools
        try {
            WebElement payBtn = w.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/div[5]/div/div/div/div[2]/div/div/button")));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", payBtn);
            new Actions(driver).moveToElement(payBtn).click().perform();
            System.out.println("'Click to Pay' button clicked.");
            return;
        } catch (Exception ignored) {}

        // Fallback: match by button text
        try {
            WebElement payBtn = w.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[normalize-space(.)='Click to Pay']")));
            new Actions(driver).moveToElement(payBtn).click().perform();
            System.out.println("'Click to Pay' button clicked (text fallback).");
        } catch (Exception e) {
            System.out.println("'Click to Pay' not found — payment page may have already loaded.");
        }
    }
}
