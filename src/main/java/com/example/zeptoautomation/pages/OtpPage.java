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

/**
 * OTP verification screen.
 *
 * waitForOtpScreen()      — detects that the OTP input has appeared.
 * waitForManualOtpEntry() — pauses and waits for the user to type the OTP
 *                           directly in the browser window, then returns
 *                           a HomePage once login completes.
 */
public class OtpPage extends BasePage {

    static final int OTP_WAIT_SECONDS = 90;

    @FindBy(css = "input[type='tel'], input[type='number'], input[inputmode='numeric'], input[maxlength='4'], input[maxlength='6']")
    private WebElement otpInput;

    public OtpPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Wait for the OTP input to appear on screen.
     * Non-fatal — warns and continues if not auto-detected.
     */
    public OtpPage waitForOtpScreen() {
        WebDriverWait otpWait = new WebDriverWait(driver, Duration.ofSeconds(20));

        try {
            otpWait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(
                    "input[type='tel']," +
                    "input[type='number']," +
                    "input[inputmode='numeric']," +
                    "input[maxlength='4']," +
                    "input[maxlength='6']"
            )));
            System.out.println("OTP screen detected (CSS).");
            return this;
        } catch (Exception ignored) {}

        try {
            otpWait.until(d -> {
                Object el = ((JavascriptExecutor) d).executeScript(
                        "return Array.from(document.querySelectorAll('input'))" +
                        ".find(i => i.type !== 'hidden' && i.offsetParent !== null);"
                );
                return el != null;
            });
            System.out.println("OTP screen detected (JS fallback).");
            return this;
        } catch (Exception ignored) {}

        System.out.println("WARNING: OTP input element not auto-detected. Check the browser.");
        return this;
    }

    /**
     * Print an instruction banner, then wait up to 90 s for the user to type
     * the OTP in the browser window and for Zepto to complete login.
     *
     * Login completion is detected by EITHER:
     *   (a) the page URL changing away from the OTP screen, OR
     *   (b) the OTP input disappearing from the DOM.
     */
    public HomePage waitForManualOtpEntry() {
        System.out.println("=======================================================");
        System.out.println("ACTION REQUIRED: Enter the OTP in the browser window.");
        System.out.printf("You have %d seconds.%n", OTP_WAIT_SECONDS);
        System.out.println("=======================================================");

        String urlAtOtpScreen = driver.getCurrentUrl();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(OTP_WAIT_SECONDS)).until(d -> {
                if (!d.getCurrentUrl().equals(urlAtOtpScreen)) return true;
                return d.findElements(By.cssSelector(
                        "input[type='tel'], input[type='number'], input[inputmode='numeric']"
                )).isEmpty();
            });
        } catch (Exception e) {
            System.out.println("WARNING: Login completion not detected within timeout. Continuing.");
        }

        System.out.println("Continuing after OTP step. URL: " + driver.getCurrentUrl());
        return new HomePage(driver);
    }
}
