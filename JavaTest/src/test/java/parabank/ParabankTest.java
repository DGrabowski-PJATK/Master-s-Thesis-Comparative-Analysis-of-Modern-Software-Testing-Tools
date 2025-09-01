// Java
package parabank;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.selenium.Reporter;
import org.selenium.ScrollUtils;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Random;

import static io.qameta.allure.Allure.step;
import static org.selenium.WebDriverWaiter.waitForVisibilityShortTime;

@Epic("Parabank E2E")
@Feature("Scenariusz E2E 1:1")
@TestMethodOrder(MethodOrderer.DisplayName.class)
public class ParabankTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private Path katalog;

    @BeforeEach
    void setUp() {
        katalog = Path.of("C:", "Users", "dgrab", "IdeaProjects", "Dom1", "src", "main", "resources", "ss");
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().window().maximize();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("01. Scenariusz E2E 1:1")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Rejestracja użytkownika, otwarcie kont, przelew, Bill Pay, aktualizacja danych, wniosek kredytowy, przegląd konta, zewnętrzny link, sekcja admin i kontakt.")
    @Story("Użytkownik może kompletne przejść ścieżkę E2E w Parabank")
    void e2eParabank() {
        Random random = new Random();
        int rnd = random.nextInt(1000);

        step("Wejście na stronę i nawigacja do rejestracji", () -> {
            driver.get("http://localhost:8080/parabank/index.htm?ConnType=JDBC");
            driver.findElement(By.xpath("//a[(text()='Register')]")).click();
        });

        step("Rejestracja nowego użytkownika", () -> {
            driver.findElement(By.id("customer.firstName")).sendKeys("Admin");
            driver.findElement(By.id("customer.lastName")).sendKeys("Admin");
            driver.findElement(By.id("customer.address.street")).sendKeys("Testowa");
            driver.findElement(By.id("customer.address.city")).sendKeys("Testowo");
            driver.findElement(By.id("customer.address.state")).sendKeys("Pjatk");
            driver.findElement(By.id("customer.address.zipCode")).sendKeys("22-222");
            driver.findElement(By.id("customer.phoneNumber")).sendKeys("888123123");
            driver.findElement(By.id("customer.ssn")).sendKeys("123456789");
            driver.findElement(By.id("customer.username")).sendKeys("Admin" + rnd);
            driver.findElement(By.id("customer.password")).sendKeys("Admin");
            driver.findElement(By.id("repeatedPassword")).sendKeys("Admin");
            driver.findElement(By.xpath("//input[@value='Register']")).click();
            driver.findElement(By.xpath("//p[text()='Experience the difference']"));
        });

        step("Otwarcie pierwszego nowego konta", () -> {
            driver.findElement(By.xpath("//a[text()='Open New Account']")).click();
            driver.findElement(By.xpath("//option[@value='1']")).click();
            driver.findElement(By.xpath("//input[@value='Open New Account']")).click();
            driver.findElement(By.xpath("//p[text()='Congratulations, your account is now open.']"));
        });

        step("Pobranie numeru konta i zapis do JSON", () -> {
            WebElement accountIdElement = driver.findElement(By.id("newAccountId"));
            String accountId = accountIdElement.getText();
            JSONObject userData = new JSONObject();
            userData.put("accountId", accountId);
            JSONArray userArray = new JSONArray();
            userArray.add(userData);
            try (FileWriter file = new FileWriter("src/main/resources/new_user.json")) {
                file.write(userArray.toJSONString());
                file.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            accountIdElement.click();
        });

        step("Otwarcie drugiego konta", () -> {
            driver.findElement(By.xpath("//a[text()='Open New Account']")).click();
            driver.findElement(By.xpath("//option[@value='0']")).click();
            driver.findElement(By.xpath("//input[@value='Open New Account']")).click();
            driver.findElement(By.xpath("//p[text()='Congratulations, your account is now open.']"));
        });

        step("Przelew środków pomiędzy kontami", () -> {
            driver.findElement(By.xpath("//a[text()='Accounts Overview']")).click();
            driver.findElement(By.xpath("//a[text()='Transfer Funds']")).click();
            driver.findElement(By.id("amount")).sendKeys("1000");
            driver.findElement(By.xpath("//select[@id='fromAccountId']/option[1]")).click();
            driver.findElement(By.xpath("//select[@id='toAccountId']/option[2]")).click();
            driver.findElement(By.xpath("//input[@value='Transfer']")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[@id='amountResult'][text()='$1000.00']")));
            driver.findElement(By.xpath("//span[@id='amountResult'][text()='$1000.00']"));
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
        });

        step("Bill Pay – wysłanie płatności", () -> {
            driver.findElement(By.xpath("//a[text()='Accounts Overview']")).click();
            driver.findElement(By.xpath("//a[text()='Bill Pay']")).click();
            driver.findElement(By.xpath("//input[@name='payee.name']")).sendKeys("Polsko");
            driver.findElement(By.xpath("//input[@name='payee.address.street']")).sendKeys("Japonska");
            driver.findElement(By.xpath("//input[@name='payee.address.city']")).sendKeys("Warszawa");
            driver.findElement(By.xpath("//input[@name='payee.address.state']")).sendKeys("Stolicati");
            driver.findElement(By.xpath("//input[@name='payee.address.zipCode']")).sendKeys("22-222");
            driver.findElement(By.xpath("//input[@name='payee.phoneNumber']")).sendKeys("888123123");
            driver.findElement(By.xpath("//input[@name='payee.accountNumber']")).sendKeys("56308799973449032930237397");
            driver.findElement(By.xpath("//input[@name='verifyAccount']")).sendKeys("56308799973449032930237397");
            driver.findElement(By.xpath("//input[@name='amount']")).sendKeys("1000");
            driver.findElement(By.xpath("//input[@value='Send Payment']")).click();
            driver.findElement(By.xpath("//a[text()='Find Transactions']")).click();
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
        });

        step("Aktualizacja danych kontaktowych", () -> {
            driver.findElement(By.xpath("//a[text()='Update Contact Info']")).click();
            driver.findElement(By.id("customer.firstName")).clear();
            driver.findElement(By.id("customer.firstName")).sendKeys("User");
            driver.findElement(By.id("customer.lastName")).clear();
            driver.findElement(By.id("customer.lastName")).sendKeys("User");
            driver.findElement(By.id("customer.address.street")).clear();
            driver.findElement(By.id("customer.address.street")).sendKeys("Pjatk");
            driver.findElement(By.id("customer.address.city")).clear();
            driver.findElement(By.id("customer.address.city")).sendKeys("Warszawa");
            driver.findElement(By.id("customer.address.state")).clear();
            driver.findElement(By.id("customer.address.state")).sendKeys("małopolska");
            driver.findElement(By.id("customer.address.zipCode")).clear();
            driver.findElement(By.id("customer.address.zipCode")).sendKeys("32-222");
            driver.findElement(By.id("customer.phoneNumber")).clear();
            driver.findElement(By.id("customer.phoneNumber")).sendKeys("666123123");
            driver.findElement(By.xpath("//input[@value='Update Profile']")).click();
            driver.findElement(By.xpath("//p[normalize-space(text())='Your updated address and phone number have been added to the system.']"));
        });

        step("Wniosek o kredyt i weryfikacja statusu", () -> {
            driver.findElement(By.xpath("//a[text()='Request Loan']")).click();
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
            driver.findElement(By.id("amount")).sendKeys("100");
            driver.findElement(By.id("downPayment")).sendKeys("10");
            driver.findElement(By.xpath("//option[2]")).click();
            driver.findElement(By.xpath("//input[@value='Apply Now']")).click();
            driver.findElement(By.xpath("//p[normalize-space(text())='Congratulations, your loan has been approved.']"));
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
            waitForVisibilityShortTime(driver, "//td[normalize-space(text())='Wealth Securities Dynamic Loans (WSDL)']");
            driver.findElement(By.xpath("//td[normalize-space(text())='Wealth Securities Dynamic Loans (WSDL)']"));
            waitForVisibilityShortTime(driver, "//td[normalize-space(text())='Approved']");
        });

        step("Szczegóły konta i filtr transakcji", () -> {
            driver.findElement(By.id("newAccountId")).click();
            driver.findElement(By.xpath("//h1[text()='Account Details']"));
            driver.findElement(By.xpath("//option[@value='marca']")).click();
            driver.findElement(By.xpath("//option[@value='Debit']")).click();
            driver.findElement(By.xpath("//input[@value='Go']")).click();
            driver.findElement(By.xpath("//b[normalize-space(text())='No transactions found.']"));
        });

        step("Sekcja About Us i zewnętrzny link", () -> {
            driver.findElement(By.xpath("//a[text()='About Us']")).click();
            WebElement link = driver.findElement(By.xpath("//a[text()='www.parasoft.com']"));
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
            String href = link.getAttribute("href");
            String parent = driver.getWindowHandle();
            driver.switchTo().newWindow(WindowType.TAB).get(href);
            driver.switchTo().window(parent);
            driver.findElement(By.xpath("//a[text()='Services']")).click();
            waitForVisibilityShortTime(driver, "//a[text()='{http://store.parabank.parasoft.com/}Bookstore']");
        });

        step("Sekcja linków i administrator + powrót do góry", () -> {
            ScrollUtils.scrollToElement(driver, "//a[text()='http://localhost:8080/parabank/services/bank?_wadl&type=xml']");
            Reporter.takeAScreenshot(driver, "screenshot", katalog);
            ScrollUtils.scrollToTop(driver);
            driver.findElement(By.xpath("//a[text()='Admin Page']")).click();
        });

        step("Formularz kontaktowy do Customer Care", () -> {
            driver.findElement(By.xpath("//a[text()='contact']")).click();
            driver.findElement(By.id("name")).sendKeys("Kazimierz");
            driver.findElement(By.id("email")).sendKeys("s291202pjwstk.edu.pl");
            driver.findElement(By.id("phone")).sendKeys("888123123");
            String tresc = """
                    Szanowni Państwo,
                    
                    Zwracam się z uprzejmą prośbą o przesłanie szczegółowych informacji dotyczących mojego rachunku osobistego, w szczególności:
                    
                    aktualnego salda,
                    
                    ostatnich pięciu transakcji,
                    
                    dostępnych opcji oszczędnościowych.
                    
                    Proszę także o informację, czy istnieje możliwość uruchomienia dodatkowej karty debetowej do mojego konta.
                    
                    Z góry dziękuję za pomoc i oczekuję na odpowiedź w najbliższym możliwym terminie.
                    
                    Z poważaniem,
                    Jan Kowalski
                    """;
            WebElement textarea = driver.findElement(By.id("message"));
            textarea.sendKeys(tresc);
            driver.findElement(By.xpath("//input[@value='Send to Customer Care']")).click();
            System.out.println(driver.getTitle());
        });
    }


}