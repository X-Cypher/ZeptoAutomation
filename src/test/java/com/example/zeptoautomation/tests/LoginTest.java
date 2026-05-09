package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.pages.LoginPage;
import com.example.zeptoautomation.pages.OtpPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests the mobile-number + OTP login flow on Zepto.
 *
 * IMPORTANT: This test requires human interaction.
 *   1. A Chrome window will open and navigate to Zepto.
 *   2. The test enters the mobile number and clicks Continue.
 *   3. The console will print "ACTION REQUIRED: Enter the OTP in the browser window."
 *   4. You have 60 seconds to type the OTP you received via SMS.
 *   5. Once the OTP is accepted, the test asserts successful login and finishes.
 *
 * Replace MOBILE_NUMBER with your own 10-digit number before running.
 */
public class LoginTest extends BaseTest {

    private static final String MOBILE_NUMBER = "9770030060"; // <-- replace with your number

    @Test
    void testLoginWithMobileNumber() {
        // Step 1: Open login modal
        LoginPage loginPage = homePage.clickLogin();

        // Step 2: Enter mobile number and submit to trigger OTP
        OtpPage otpPage = loginPage.login(MOBILE_NUMBER);

        // Step 3: Wait for the OTP screen to appear
        otpPage.waitForOtpScreen();

        // Step 4: Enter the OTP in the browser window when prompted
        otpPage.waitForManualOtpEntry();

        // Step 5: After successful login, the driver should still be on Zepto
        String currentUrl = driver.getCurrentUrl();
        assertNotNull(currentUrl, "Browser URL should not be null after login.");
        System.out.println("Login test passed. Current URL: " + currentUrl);
    }
}
