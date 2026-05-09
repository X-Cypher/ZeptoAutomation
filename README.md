# Zepto Automation — Selenium POM Framework

End-to-end Selenium automation for [zeptonow.com](https://www.zeptonow.com) using the
Page Object Model pattern, `PageFactory` / `@FindBy`, JUnit 5, and WebDriverManager.

---

## Tech Stack

| Tool | Version |
|------|---------|
| Java | 21 |
| Maven | 3.8+ |
| Selenium WebDriver | 4.20.0 |
| WebDriverManager | 5.8.0 |
| JUnit Jupiter | 5.10.2 |

---

## Project Structure

```
src/
├── main/java/com/example/zeptoautomation/
│   ├── base/
│   │   ├── DriverFactory.java      # Creates & manages a singleton ChromeDriver
│   │   └── BasePage.java           # Parent for all pages; init PageFactory + shared helpers
│   ├── pages/
│   │   ├── HomePage.java           # Landing page: open, search, go to cart
│   │   ├── LoginPage.java          # Mobile-number login form
│   │   ├── OtpPage.java            # OTP screen; pauses for manual OTP entry
│   │   ├── SearchResultsPage.java  # Search result grid; add products
│   │   ├── CartPage.java           # Cart contents; proceed to checkout
│   │   └── CheckoutPage.java       # Checkout page verification
│   └── utils/
│       └── WaitUtils.java          # Reusable explicit-wait helpers
│
└── test/java/com/example/zeptoautomation/tests/
    ├── BaseTest.java       # @BeforeEach / @AfterEach driver lifecycle
    ├── LoginTest.java      # Open → Login → wait for manual OTP → assert login
    ├── SearchTest.java     # Search "Amul milk" → print & assert results
    ├── AddToCartTest.java  # Search → add first result → verify cart not empty
    └── CheckoutTest.java   # Add item → proceed to checkout → verify page loaded
```

---

## Prerequisites

1. **Java 21** — verify with `java -version`
2. **Maven 3.8+** — verify with `mvn -version`
3. **Google Chrome** — any recent stable version; WebDriverManager downloads the matching ChromeDriver automatically
4. An active internet connection (Zepto is a live site)

---

## Setup

### 1. Clone / open the project

Open the folder `zeptoautomation` in IntelliJ IDEA.

### 2. Reload Maven (fixes the "Java 1.7" IDE warning)

IntelliJ may show a "Compiling for Java version 1.7" warning until it loads the
updated `pom.xml`.  Fix it in one step:

```
Maven tool window (right side) → ⟳ Reload All Maven Projects
```

Or via the notification banner that appears at the bottom of the editor.

### 3. Before running LoginTest — set your mobile number

Open [LoginTest.java](src/test/java/com/example/zeptoautomation/tests/LoginTest.java)
and replace the placeholder:

```java
private static final String MOBILE_NUMBER = "9999999999"; // <-- your 10-digit number
```

---

## Running the Tests

### All tests (Maven)

```bash
mvn test
```

### Single test class (Maven)

```bash
mvn test -Dtest=SearchTest
mvn test -Dtest=LoginTest
mvn test -Dtest=AddToCartTest
mvn test -Dtest=CheckoutTest
```

### From IntelliJ

Right-click any test class → **Run 'ClassName'**

---

## Test Descriptions

### LoginTest *(requires human interaction)*

1. Opens Chrome and navigates to Zepto.
2. Clicks the Login button and enters your mobile number.
3. Clicks Continue — Zepto sends an OTP via SMS.
4. **Pauses for 60 seconds** and prints:
   ```
   ACTION REQUIRED: Enter the OTP in the browser window.
   You have 60 seconds.
   ```
5. After you type the OTP in the browser, the test detects the successful login
   and asserts that the browser URL is not null.

### SearchTest *(no login needed)*

Searches for **"Amul milk"**, collects all product names from the results grid,
prints them to the console, and asserts the list is non-empty.

### AddToCartTest *(no login needed for search, login needed to see Add buttons)*

Searches for **"bread"**, clicks the first "Add" button, navigates to the cart,
and asserts the cart is not empty.

### CheckoutTest *(login required)*

Searches for **"eggs"**, adds the first result, proceeds to checkout, and verifies
the checkout page loaded by checking for its container element.

---

## Updating Selectors

Zepto is a React single-page app; class names and `data-testid` attributes can
change between deployments. If a test fails with `NoSuchElementException` or
`TimeoutException`:

1. Open Chrome DevTools (`F12`) on the relevant Zepto page.
2. Use the **Inspector** (Elements panel) to find the correct CSS selector or
   XPath for the element.
3. Update the `@FindBy` annotation in the corresponding page class.

Key files to check:

| Symptom | File to update |
|---------|---------------|
| Can't click Login | [HomePage.java](src/main/java/com/example/zeptoautomation/pages/HomePage.java) — `loginLink` |
| Mobile input not found | [LoginPage.java](src/main/java/com/example/zeptoautomation/pages/LoginPage.java) — `mobileNumberInput` |
| OTP input not found | [OtpPage.java](src/main/java/com/example/zeptoautomation/pages/OtpPage.java) — `firstOtpInput` |
| Post-login not detected | [OtpPage.java](src/main/java/com/example/zeptoautomation/pages/OtpPage.java) — `postLoginIndicator` |
| Search bar not found | [HomePage.java](src/main/java/com/example/zeptoautomation/pages/HomePage.java) — `searchInput` |
| No product cards / Add buttons | [SearchResultsPage.java](src/main/java/com/example/zeptoautomation/pages/SearchResultsPage.java) |
| Cart items missing | [CartPage.java](src/main/java/com/example/zeptoautomation/pages/CartPage.java) |
| Checkout page not verified | [CheckoutPage.java](src/main/java/com/example/zeptoautomation/pages/CheckoutPage.java) |

---

## Notes

- **No headless mode** — the browser opens visibly so you can enter the OTP manually.
- **Explicit waits only** — `Thread.sleep` is avoided everywhere except
  `WaitUtils.hardWait`, which exists as a last resort.
- **Location prompt** — Zepto may show a "Set delivery location" modal on first
  visit. Dismiss it manually or add automation to handle it in `HomePage.open()`.
- **OTP timeout** is 60 seconds (configurable in `OtpPage.MANUAL_OTP_TIMEOUT_SECONDS`).
