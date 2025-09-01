package juiceshop;

import io.qameta.allure.*;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.selenium.ScrollUtils;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;

import static io.qameta.allure.Allure.step;
import static org.selenium.WebDriverWaiter.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Epic("Juice Shop E2E")
@Feature("Full Checkout Flow")
public class JuiceShopTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private String email;
    private final String password = "Test123!";

    @BeforeAll
    public void setUp() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
        email = "user" + System.currentTimeMillis() + "@test.com";
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Full E2E flow: register, login, add to basket, checkout, confirm order")
    @Story("User can register, login and buy product")
    public void testFullE2EFlow() throws IOException {
        JSONObject testLog = new JSONObject();

        step("Open Juice Shop", () -> {
            driver.get("http://localhost:3000");
            testLog.put("step1", "Opened Juice Shop");
        });

        step("Close welcome banner", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[aria-label='Close Welcome Banner']"))).click();
            testLog.put("step2", "Closed welcome banner");
        });

        step("Navigate to registration form", () -> {
            driver.findElement(By.id("navbarAccount")).click();
            driver.findElement(By.id("navbarLoginButton")).click();
            waitForInvisibility(driver, "//*[normalize-space(text())='Force page reload']");
            waitForClickableAndClick(driver, ("//a[normalize-space(text())='Not yet a customer?']"));
        });

        step("Register new user", () -> {
            waitForVisibilityAndSendKeys(driver, By.id("emailControl"), email);
            driver.findElement(By.id("passwordControl")).sendKeys(password);
            driver.findElement(By.id("repeatPasswordControl")).sendKeys(password);
            driver.findElement(By.cssSelector("mat-select[name='securityQuestion']")).click();
            waitForClickableAndClick(driver, By.xpath("//span[normalize-space(text())='Your favorite book?']"));
            driver.findElement(By.id("securityAnswerControl")).sendKeys("Juice");
            driver.findElement(By.id("registerButton")).click();
            testLog.put("step3", "Registered new user: " + email);
        });

        step("Login as registered user", () -> {
            waitForInvisibility(driver, "//*[normalize-space(text())='Force page reload']");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(email);
            driver.findElement(By.id("password")).sendKeys(password);
            driver.findElement(By.id("loginButton")).click();
            testLog.put("step4", "Logged in successfully");
        });

        step("Add Apple Juice to basket", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//mat-card[contains(.,'Apple Juice (1000ml)')]//button"))).click();
            testLog.put("step5", "Added Apple Juice to basket");
        });

        step("Proceed to checkout", () -> {
            driver.findElement(By.cssSelector("button[routerlink='/basket']")).click();
            waitForInvisibility(driver, "//*[normalize-space(text())='Force page reload']");
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button//span[contains(text(),'Checkout')]"))).click();
        });

        step("Add new address", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[contains(text(),'Add New Address')]"))).click();
            driver.findElement(By.cssSelector("input[placeholder='Please provide a country.']")).sendKeys("Poland");
            driver.findElement(By.cssSelector("input[placeholder='Please provide a name.']")).sendKeys("Test User");
            driver.findElement(By.cssSelector("input[placeholder='Please provide a mobile number.']")).sendKeys("123456789");
            driver.findElement(By.cssSelector("input[placeholder='Please provide a ZIP code.']")).sendKeys("00-001");
            driver.findElement(By.cssSelector("textarea[placeholder='Please provide an address.']")).sendKeys("Test Street 1");
            driver.findElement(By.cssSelector("input[placeholder='Please provide a city.']")).sendKeys("Warsaw");
            driver.findElement(By.cssSelector("input[placeholder='Please provide a state.']")).sendKeys("Mazowieckie");
            Thread.sleep(4000);
            ScrollUtils.scrollToElementAndClick(driver,"//span[contains(text(),'Submit')]");
            testLog.put("step6", "Address added");
        });

        step("Select delivery and payment", () -> {
            Thread.sleep(1000);
            waitForVisibilityAndClick(driver, "//div[@class='mdc-radio']");
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[contains(text(),'Continue')]"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//mat-cell[contains(.,'One Day Delivery')]"))).click();
            waitForVisibilityAndClick(driver, "//a[normalize-space(text())='Me want it!']");
            driver.findElement(By.xpath("//span[contains(text(),'Continue')]")).click();
        });

        step("Add credit card and confirm order", () -> {
            waitForVisibilityAndClick(driver, "//mat-panel-description[normalize-space(text())='Add a credit or debit card']");
            waitForVisibilityAndSendKeys(driver, By.id("mat-input-17"), "Dominik");
            driver.findElement(By.xpath("//input[@type='number']")).sendKeys("4444555566667777");
            driver.findElement(By.xpath("//option[@value='12']")).click();
            driver.findElement(By.xpath("//option[@value='2080']")).click();
            driver.findElement(By.xpath("//span[normalize-space(text())='Submit']")).click();
            waitForVisibilityAndClick(driver, "//div[@class='mdc-radio']");
            driver.findElement(By.xpath("//span[normalize-space(text())='Continue']")).click();
            waitForVisibilityAndClick(driver, By.id("checkoutButton"));
        });

        step("Verify order confirmation", () -> {
            WebElement confirmation = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(),'Thank you for your purchase!')]")));
            Assertions.assertTrue(confirmation.isDisplayed(), "Nie wyświetliło się potwierdzenie zamówienia!");
            testLog.put("step7", "Order placed successfully");
        });

        // zapis do JSON logu
        try (FileWriter file = new FileWriter("juiceshop_test_log.json")) {
            file.write(testLog.toJSONString());
        }
    }

    @AfterAll
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
