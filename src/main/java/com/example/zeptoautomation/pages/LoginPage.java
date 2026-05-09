package com.example.zeptoautomation.pages;

import com.example.zeptoautomation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Login modal / page on Zepto.
 *
 * Flow: click Login in header → enter mobile number → click Continue → OTP screen appears.
 *
 * NOTE: Update @FindBy locators if Zepto changes its DOM.
 */
public class LoginPage extends BasePage {

    // ── Elements ──────────────────────────────────────────────────────────────

    /**
     * DOM confirmed: <input type="tel" placeholder="Enter Phone Number" inputmode="text">
     */
    @FindBy(css = "input[type='tel'][placeholder='Enter Phone Number'], input[type='tel']")
    private WebElement mobileNumberInput;

    /**
     * DOM confirmed: <button text="Continue" type="button"> — exact text match.
     */
    @FindBy(xpath = "//button[normalize-space(text())='Continue'] | //button[normalize-space(.)='Continue']")
    private WebElement continueButton;

    // ─────────────────────────────────────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Type a 10-digit mobile number into the phone field.
     * Do NOT include the country code (+91); Zepto adds it automatically.
     */
    public LoginPage enterMobileNumber(String mobileNumber) {
        type(mobileNumberInput, mobileNumber);
        return this;
    }

    /**
     * Click the "Continue" button to request an OTP.
     * Returns an OtpPage so the test can wait for the user to enter the OTP.
     */
    public OtpPage submitMobileNumber() {
        click(continueButton);
        return new OtpPage(driver);
    }

    /**
     * Convenience: enter mobile number and immediately submit.
     */
    public OtpPage login(String mobileNumber) {
        enterMobileNumber(mobileNumber);
        return submitMobileNumber();
    }
}
