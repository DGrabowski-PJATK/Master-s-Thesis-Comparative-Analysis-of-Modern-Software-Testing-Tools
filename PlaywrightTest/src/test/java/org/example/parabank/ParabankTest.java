package org.example.parabank;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;

import io.qameta.allure.*;
import static io.qameta.allure.Allure.step;

import java.nio.file.Path;
import java.util.Random;

@Epic("Parabank E2E")
@Feature("Banking full user flow")
public class ParabankTest {
    static Playwright playwright;
    static Browser browser;
    BrowserContext context;
    Page page;
    Random random = new Random();
    int rnd = random.nextInt(1000);

    private boolean testFailed = false;

    @RegisterExtension
    TestWatcher watcher = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext ctx, Throwable cause) {
            testFailed = true;
            if (page != null) {
                try {
                    page.pause();
                } catch (Exception ignored) { }
            }
        }
    };

    @BeforeAll
    static void setupAll() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
    }

    @BeforeEach
    void setup() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setRecordVideoDir(Path.of("videos/")));
        page = context.newPage();
    }

    @AfterEach
    void teardown() {

    }

    @AfterAll
    static void teardownAll() {

    }

    @Test
    @Owner("TwojeImie")
    @DisplayName("E2E: Rejestracja, produkty, transfer, płatności i kontakt (Parabank)")
    @Description("Pełny przepływ Parabank: rejestracja, otwarcie kont, transfer, bill pay, wyszukiwanie transakcji, aktualizacja profilu, wniosek o pożyczkę, przegląd usług i kontakt.")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Użytkownik może wykonać pełny zestaw operacji bankowych")
    void fullParabankFlow() {
        step("Wejście na stronę Parabank", () -> {
            page.navigate("http://localhost:8080/parabank/index.htm?ConnType=JDBC");
        });

        step("Rejestracja nowego użytkownika", () -> {
            page.click("text=Register");
            page.fill("#customer\\.firstName", "Admin");
            page.fill("#customer\\.lastName", "Admin");
            page.fill("#customer\\.address\\.street", "Koszykowa");
            page.fill("#customer\\.address\\.city", "Warszawa");
            page.fill("#customer\\.address\\.state", "mazowieckie");
            page.fill("#customer\\.address\\.zipCode", "02-008");
            page.fill("#customer\\.phoneNumber", "888123123");
            page.fill("#customer\\.ssn", "123456789");
            page.fill("#customer\\.username", "Admin" + rnd);
            page.fill("#customer\\.password", "Admin");
            page.fill("#repeatedPassword", "Admin");
            page.click("//input[@value='Register']");
            page.waitForSelector("text=Experience the difference");
        });

        step("Otwarcie nowego konta Checking", () -> {
            page.click("text=Open New Account");
            page.selectOption("#type", new SelectOption().setIndex(1));
            page.click("input[value='Open New Account']");
            page.waitForSelector("text=Congratulations, your account is now open.");
            page.click("#newAccountId");
        });

        step("Otwarcie nowego konta Savings", () -> {
            page.click("text=Open New Account");
            page.selectOption("#type", new SelectOption().setIndex(0));
            page.click("input[value='Open New Account']");
            page.waitForSelector("text=Congratulations, your account is now open.");
        });

        step("Transfer pieniędzy między kontami", () -> {
            page.click("text=Accounts Overview");
            page.click("text=Transfer Funds");
            page.fill("#amount", "1000");
            page.selectOption("#fromAccountId", new SelectOption().setIndex(0));
            page.selectOption("#toAccountId", new SelectOption().setIndex(1));
            page.click("input[value='Transfer']");
            page.waitForSelector("#amountResult:has-text('$1000.00')");
        });

        step("Opłata rachunku (Bill Pay)", () -> {
            page.click("text=Accounts Overview");
            page.click("text=Bill Pay");
            page.fill("input[name='payee.name']", "Polsko");
            page.fill("input[name='payee.address.street']", "Japonska");
            page.fill("input[name='payee.address.city']", "Warszawa");
            page.fill("input[name='payee.address.state']", "Stolicati");
            page.fill("input[name='payee.address.zipCode']", "22-222");
            page.fill("input[name='payee.phoneNumber']", "888123123");
            page.fill("input[name='payee.accountNumber']", "56308799973449032930237397");
            page.fill("input[name='verifyAccount']", "56308799973449032930237397");
            page.fill("input[name='amount']", "1000");
            page.click("input[value='Send Payment']");
        });

        step("Przejście do wyszukiwania transakcji", () -> {
            page.click("text=Find Transactions");
        });

        step("Aktualizacja danych profilu", () -> {
            page.click("text=Update Contact Info");
            page.fill("#customer\\.firstName", "User");
            page.fill("#customer\\.lastName", "User");
            page.fill("#customer\\.address\\.street", "Pjatk");
            page.fill("#customer\\.address\\.city", "Warszawa");
            page.fill("#customer\\.address\\.state", "małopolska");
            page.fill("#customer\\.address\\.zipCode", "32-222");
            page.fill("#customer\\.phoneNumber", "666123123");
            page.click("input[value='Update Profile']");
            page.waitForSelector("text=Your updated address and phone number have been added");
        });

        step("Złożenie wniosku o pożyczkę", () -> {
            page.click("text=Request Loan");
            page.fill("#amount", "100");
            page.fill("#downPayment", "10");
            page.selectOption("select[id='fromAccountId']", new SelectOption().setIndex(1));
            page.click("input[value='Apply Now']");
            page.waitForSelector("text=Congratulations, your loan has been approved.");
        });

        step("Przegląd transakcji na koncie", () -> {
            page.waitForSelector("text=Wealth Securities Dynamic Loans (WSDL)");
            page.waitForSelector("text=Approved");
            page.click("#newAccountId");
            page.waitForSelector("h1:has-text('Account Details')");
            page.selectOption("select[name='month']", "marca");
            page.selectOption("select[name='transactionType']", "Debit");
            page.click("input[value='Go']");
            page.waitForSelector("text=No transactions found.");
        });

        step("Sekcja About Us i otwarcie linku zewnętrznego", () -> {
            page.click("text=About Us");
            String href = page.getAttribute("a:text('www.parasoft.com')", "href");
            Page newTab = context.newPage();
            newTab.navigate(href);
            newTab.close();
        });

        step("Sekcja Services", () -> {
            page.click("text=Services");
            page.waitForSelector("text=Bookstore");
            page.evaluate("window.scrollTo(0,0)");
        });

        step("Kontakt przez formularz w Admin Page", () -> {
            page.click("text=Admin Page");
            page.click("text=contact");
            page.fill("#name", "Kazimierz");
            page.fill("#email", "s291202@pjwstk.edu.pl");
            page.fill("#phone", "888123123");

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
            page.fill("#message", tresc);
            page.click("input[value='Send to Customer Care']");
        });

        step("Wypisz tytuł strony do konsoli", () -> {
            System.out.println("Tytuł strony: " + page.title());
        });
    }
}