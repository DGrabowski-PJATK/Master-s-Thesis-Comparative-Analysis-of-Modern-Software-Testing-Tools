package org.example.juiceshop;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import io.qameta.allure.*;
import static io.qameta.allure.Allure.step;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Epic("Juice Shop E2E")
@Feature("Full Checkout Flow")
public class JuiceShopTest {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private String email;
    private final String password = "Test123!";

    @BeforeAll
    void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        context = browser.newContext();
        page = context.newPage();
        email = "user" + System.currentTimeMillis() + "@test.com";
    }

    @Test
    @Owner("Dominik Grabowski")
    @DisplayName("E2E: Rejestracja, logowanie i zakup produktu (Apple Juice)")
    @Description("Full E2E flow: register, login, add to basket, checkout, confirm order")
    @Story("User can register, login and buy product")
    void testFullE2EFlow() throws IOException {
        Map<String, String> testLog = new HashMap<>();

        step("Open Juice Shop", () -> {
            page.navigate("http://localhost:3000");
            testLog.put("step1", "Opened Juice Shop");
        });

        step("Close welcome banner", () -> {
            page.click("button[aria-label='Close Welcome Banner']");
            testLog.put("step2", "Closed welcome banner");
        });

        step("Navigate to registration form", () -> {
            page.click("#navbarAccount");
            page.click("#navbarLoginButton");
            page.click("text=Not yet a customer?");
            testLog.put("step3", "Opened registration form");
        });

        step("Register new user", () -> {
            page.fill("#emailControl", email);
            page.fill("#passwordControl", password);
            page.fill("#repeatPasswordControl", password);
            page.click("mat-select[name='securityQuestion']");
            page.click("text=Your favorite book?");
            page.fill("#securityAnswerControl", "Juice");
            page.click("#registerButton");
            testLog.put("step4", "Registered new user: " + email);
        });

        step("Login as registered user", () -> {
            page.fill("#email", email);
            page.fill("#password", password);
            page.click("#loginButton");
            testLog.put("step5", "Logged in successfully");
        });

        step("Add Apple Juice to basket", () -> {
            page.locator("mat-card")
                    .filter(new Locator.FilterOptions().setHasText("Apple Juice (1000ml)"))
                    .locator("button")
                    .click();
            testLog.put("step6", "Added Apple Juice to basket");
        });

        step("Proceed to checkout", () -> {
            page.click("button[routerlink='/basket']");
            page.click("text=Checkout");
        });

        step("Add new address", () -> {
            page.click("text=Add New Address");
            page.fill("input[placeholder='Please provide a country.']", "Poland");
            page.fill("input[placeholder='Please provide a name.']", "Test User");
            page.fill("input[placeholder='Please provide a mobile number.']", "123456789");
            page.fill("input[placeholder='Please provide a ZIP code.']", "00-001");
            page.fill("textarea[placeholder='Please provide an address.']", "Test Street 1");
            page.fill("input[placeholder='Please provide a city.']", "Warsaw");
            page.fill("input[placeholder='Please provide a state.']", "Mazowieckie");
            page.click("text=Submit");
            testLog.put("step7", "Address added");

            page.click("input[type='radio']");
            page.click("text=Continue");
        });

        step("Select delivery and continue", () -> {
            page.click("mat-cell:has-text('One Day Delivery')");
            page.locator("//a[normalize-space(text())='Me want it!']").click();
            page.click("text=Continue");
        });

        step("Add credit card and continue to checkout", () -> {
            page.locator("//mat-panel-description[normalize-space(text())='Add a credit or debit card']").click();
            page.locator("//*[@id='mat-input-17']").fill("Dominik");
            page.locator("//input[@type='number']").fill("4444555566667777");
            page.selectOption("select", "12");
            page.locator("select").nth(1).selectOption("2080");
            page.locator("//span[normalize-space(text())='Submit']").click();
            page.locator("//div[@class='mdc-radio']").click();
            page.locator("//span[normalize-space(text())='Continue']").scrollIntoViewIfNeeded();
            page.locator("//span[normalize-space(text())='Continue']").click();
            page.locator("//*[@id='checkoutButton']").click();
        });

        step("Confirm order and verify", () -> {
            page.click("#checkoutButton");
            page.locator("//*[contains(text(),'Thank you for your purchase!')]").waitFor();
            boolean confirmationVisible = page.isVisible("//*[contains(text(),'Thank you for your purchase!')]");
            assertTrue(confirmationVisible, "Nie wyświetliło się potwierdzenie zamówienia!");
            testLog.put("step8", "Order placed successfully");
        });

        try (FileWriter file = new FileWriter("juiceshop_test_log_playwright.json")) {
            file.write(testLog.toString());
        }
    }

    @AfterAll
    void tearDown() {
        context.close();
        browser.close();
        playwright.close();
    }
}