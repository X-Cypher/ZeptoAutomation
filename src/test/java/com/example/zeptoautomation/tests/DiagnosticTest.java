package com.example.zeptoautomation.tests;

import com.example.zeptoautomation.base.DriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * DOM inspector — run once to capture the real element attributes on each Zepto page.
 * Output is written to  target/dom-inspection.txt
 *
 * Run with:   mvn test -Dtest=DiagnosticTest
 */
public class DiagnosticTest {

    private WebDriver driver;

    // Captures inputs, buttons, links, and data-testid elements on the current page
    private static final String INSPECT_JS = """
        return (function() {
            var lines = [];
            var url = window.location.href;
            lines.push('');
            lines.push('========================================');
            lines.push('URL: ' + url);
            lines.push('TITLE: ' + document.title);
            lines.push('========================================');

            // --- INPUTS ---
            lines.push('\\n--- INPUTS ---');
            document.querySelectorAll('input').forEach(function(el) {
                lines.push('  <input'
                    + ' type="'        + (el.type         || '') + '"'
                    + ' placeholder="' + (el.placeholder  || '') + '"'
                    + ' id="'          + (el.id           || '') + '"'
                    + ' name="'        + (el.name         || '') + '"'
                    + ' maxlength="'   + (el.getAttribute('maxlength') || '') + '"'
                    + ' role="'        + (el.getAttribute('role')       || '') + '"'
                    + ' inputmode="'   + (el.getAttribute('inputmode')  || '') + '"'
                    + ' aria-label="'  + (el.getAttribute('aria-label') || '') + '"'
                    + ' data-testid="' + (el.getAttribute('data-testid') || '') + '"'
                    + ' class="'       + (el.className || '').substring(0, 80) + '"'
                    + '>');
            });

            // --- BUTTONS ---
            lines.push('\\n--- BUTTONS ---');
            document.querySelectorAll('button').forEach(function(el) {
                var txt = el.innerText.replace(/\\s+/g, ' ').trim().substring(0, 60);
                lines.push('  <button'
                    + ' text="'        + txt + '"'
                    + ' aria-label="'  + (el.getAttribute('aria-label')  || '') + '"'
                    + ' data-testid="' + (el.getAttribute('data-testid') || '') + '"'
                    + ' type="'        + (el.type || '') + '"'
                    + ' class="'       + (el.className || '').substring(0, 80) + '"'
                    + '>');
            });

            // --- LINKS (a[href]) ---
            lines.push('\\n--- LINKS ---');
            document.querySelectorAll('a[href]').forEach(function(el) {
                var txt = el.innerText.replace(/\\s+/g, ' ').trim().substring(0, 40);
                lines.push('  <a'
                    + ' href="'        + el.getAttribute('href') + '"'
                    + ' text="'        + txt + '"'
                    + ' aria-label="'  + (el.getAttribute('aria-label')  || '') + '"'
                    + ' data-testid="' + (el.getAttribute('data-testid') || '') + '"'
                    + '>');
            });

            // --- data-testid ELEMENTS ---
            lines.push('\\n--- [data-testid] elements ---');
            document.querySelectorAll('[data-testid]').forEach(function(el) {
                var txt = el.innerText.replace(/\\s+/g, ' ').trim().substring(0, 50);
                lines.push('  <' + el.tagName.toLowerCase()
                    + ' data-testid="' + el.getAttribute('data-testid') + '"'
                    + ' text="'        + txt + '"'
                    + ' aria-label="'  + (el.getAttribute('aria-label') || '') + '"'
                    + '>');
            });

            // --- aria-label ELEMENTS ---
            lines.push('\\n--- [aria-label] elements ---');
            document.querySelectorAll('[aria-label]').forEach(function(el) {
                lines.push('  <' + el.tagName.toLowerCase()
                    + ' aria-label="'  + el.getAttribute('aria-label') + '"'
                    + ' data-testid="' + (el.getAttribute('data-testid') || '') + '"'
                    + ' text="'        + el.innerText.replace(/\\s+/g, ' ').trim().substring(0, 40) + '"'
                    + '>');
            });

            // --- h1 / h2 / h3 / h4 text ---
            lines.push('\\n--- HEADINGS ---');
            document.querySelectorAll('h1,h2,h3,h4').forEach(function(el) {
                lines.push('  <' + el.tagName.toLowerCase() + '> '
                    + el.innerText.replace(/\\s+/g, ' ').trim().substring(0, 80));
            });

            return lines.join('\\n');
        })();
        """;

    @BeforeEach
    void setUp() {
        driver = DriverFactory.getDriver();
    }

    @AfterEach
    void tearDown() {
        DriverFactory.quitDriver();
    }

    @Test
    void inspectAllPages() throws Exception {
        StringBuilder report = new StringBuilder();
        report.append("ZEPTO DOM INSPECTION REPORT\n");
        report.append("Generated by DiagnosticTest\n");

        // ── 1. Homepage ─────────────────────────────────────────────────────
        driver.get("https://www.zepto.com");
        pause(3000);
        report.append(runInspect());

        // ── 2. /search page ─────────────────────────────────────────────────
        driver.get("https://www.zepto.com/search");
        pause(3000);
        report.append(runInspect());

        // ── 3. /search with a query ─────────────────────────────────────────
        driver.get("https://www.zepto.com/search?query=milk");
        pause(4000);
        report.append(runInspect());

        // ── 4. Login modal ───────────────────────────────────────────────────
        driver.get("https://www.zepto.com");
        pause(3000);
        // Try clicking the login button to open the modal
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                "var btns = Array.from(document.querySelectorAll('button,a'));" +
                "var login = btns.find(b => b.innerText.trim().toLowerCase() === 'login');" +
                "if(login){ login.click(); return 'clicked'; } return 'not found';"
            );
            System.out.println("Login button JS click result: " + result);
            pause(2500);
        } catch (Exception ignored) {}
        report.append(runInspect());
        report.append("\n(Note: ^^^ above snapshot was taken after attempting to open the login modal)\n");

        // ── 5. Cart page ─────────────────────────────────────────────────────
        driver.get("https://www.zepto.com/cart");
        pause(3000);
        report.append(runInspect());

        // ── Write to file ────────────────────────────────────────────────────
        Path outputPath = Paths.get("target", "dom-inspection.txt");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, report.toString());

        System.out.println("\n\n========================================");
        System.out.println("DOM inspection written to: " + outputPath.toAbsolutePath());
        System.out.println("PLEASE SHARE THE CONTENTS OF THIS FILE");
        System.out.println("========================================\n");
    }

    private String runInspect() {
        try {
            return (String) ((JavascriptExecutor) driver).executeScript(INSPECT_JS);
        } catch (Exception e) {
            return "\n[inspect failed: " + e.getMessage() + "]\n";
        }
    }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
