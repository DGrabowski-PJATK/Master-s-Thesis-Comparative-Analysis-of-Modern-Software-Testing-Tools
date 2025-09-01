Cypress.Commands.add('logFound', {prevSubject: 'element'}, (subject, label = '') => {
    const $els = Cypress.$(subject);
    const details = [];
    $els.each((i, el) => {
        const $el = Cypress.$(el);
        details.push({
            index: i,
            tag: el.tagName.toLowerCase(),
            id: el.id || '',
            classes: (el.className || '').toString(),
            name: $el.attr('name') || '',
            value: $el.attr('value') || '',
            type: $el.attr('type') || '',
            text: $el.text().trim().slice(0, 120),
        });
    });

    Cypress.log({
        name: 'logFound',
        message: `${label} count=${$els.length}`,
        consoleProps: () => ({label, count: $els.length, elements: details}),
    });

    return subject;
});

Cypress.Commands.add('logSelector', (selector, label = '') => {
    return cy.get(selector).logFound(label);
});

describe('Parabank E2E 1:1', () => {
    const rnd = Math.floor(Math.random() * 10000);

    it('Pełny scenariusz E2E', () => {
        cy.allure().epic('Parabank E2E');
        cy.allure().feature('Banking full user flow');
        cy.allure().story('Użytkownik może wykonać pełny zestaw operacji bankowych');
        cy.allure().owner('TwojeImie');
        cy.allure().severity('critical');
        cy.allure().description('Rejestracja, konta (Checking/Savings), transfer, Bill Pay, profil, pożyczka, transakcje, About/Services, kontakt.');

        cy.allure().startStep('Wejście na stronę Parabank');
        cy.visit('http://localhost:8080/parabank/index.htm?ConnType=JDBC');
        cy.allure().endStep();

        cy.allure().startStep('Rejestracja nowego użytkownika');
        cy.xpath("//a[text()='Register']").click();
        cy.get('#customer\\.firstName').type('Admin');
        cy.get('#customer\\.lastName').type('Admin');
        cy.get('#customer\\.address\\.street').type('Testowa');
        cy.get('#customer\\.address\\.city').type('Testowo');
        cy.get('#customer\\.address\\.state').type('Pjatk');
        cy.get('#customer\\.address\\.zipCode').type('22-222');
        cy.get('#customer\\.phoneNumber').type('888123123');
        cy.get('#customer\\.ssn').type('123456789');
        cy.get('#customer\\.username').type('Admin' + rnd);
        cy.get('#customer\\.password').type('Admin');
        cy.get('#repeatedPassword').type('Admin');
        cy.xpath("//input[@value='Register']").click();
        cy.contains('Experience the difference').should('be.visible');
        cy.allure().endStep();

        cy.allure().startStep('Otwarcie konta Checking');
        cy.xpath("//a[text()='Open New Account']").click();
        cy.get('#type').select('1');
        cy.xpath("//input[@value='Open New Account']").click();
        cy.contains('Congratulations, your account is now open.').should('be.visible');
        cy.get('#newAccountId').click();
        cy.allure().endStep();

        cy.allure().startStep('Otwarcie konta Savings');
        cy.xpath("//a[text()='Open New Account']").click();
        cy.get('#type').select('0');
        cy.xpath("//input[@value='Open New Account']").click();
        cy.contains('Congratulations, your account is now open.').should('be.visible');
        cy.allure().endStep();

        cy.allure().startStep('Transfer środków (1000 USD) między kontami');
        cy.xpath("//a[text()='Accounts Overview']").click();
        cy.xpath("//a[text()='Transfer Funds']").click();
        cy.get('#amount').type('1000');
        cy.get('#fromAccountId').select(0);
        cy.get('#toAccountId').select(1);
        cy.xpath("//input[@value='Transfer']").click();
        cy.get('#amountResult').should('contain.text', '$1000.00');
        cy.allure().endStep();

        cy.allure().startStep('Bill Pay – wysłanie płatności');
        cy.xpath("//a[text()='Accounts Overview']").click();
        cy.xpath("//a[text()='Bill Pay']").click();
        cy.get("input[name='payee.name']").type('Polsko');
        cy.get("input[name='payee.address.street']").type('Japonska');
        cy.get("input[name='payee.address.city']").type('Warszawa');
        cy.get("input[name='payee.address.state']").type('Stolicati');
        cy.get("input[name='payee.address.zipCode']").type('22-222');
        cy.get("input[name='payee.phoneNumber']").type('888123123');
        cy.get("input[name='payee.accountNumber']").type('56308799973449032930237397');
        cy.get("input[name='verifyAccount']").type('56308799973449032930237397');
        cy.get("input[name='amount']").type('1000');
        cy.xpath("//input[@value='Send Payment']").click();
        cy.allure().endStep();

        cy.allure().startStep('Przejście do Find Transactions');
        cy.xpath("//a[text()='Find Transactions']").click();
        cy.allure().endStep();

        cy.allure().startStep('Aktualizacja danych kontaktowych');
        cy.xpath("//a[text()='Update Contact Info']").click();
        cy.get('#customer\\.firstName').clear().type('User');
        cy.get('#customer\\.lastName').clear().type('User');
        cy.get('#customer\\.address\\.street').clear().type('Pjatk');
        cy.get('#customer\\.address\\.city').clear().type('Warszawa');
        cy.get('#customer\\.address\\.state').clear().type('małopolska');
        cy.get('#customer\\.address\\.zipCode').clear().type('32-222');
        cy.get('#customer\\.phoneNumber').clear().type('666123123');
        cy.xpath("//input[@value='Update Profile']").click();
        cy.contains('Your updated address and phone number have been added').should('be.visible');
        cy.allure().endStep();

        cy.allure().startStep('Wniosek o pożyczkę (100 / 10)');
        cy.xpath("//a[text()='Request Loan']").click();
        cy.get('#amount').type('100');
        cy.get('#downPayment').type('10');
        cy.get("select[id='fromAccountId']").select(1);
        cy.xpath("//input[@value='Apply Now']").click();
        cy.contains('Congratulations, your loan has been approved.').should('be.visible');
        cy.allure().endStep();

        cy.allure().startStep('Przegląd transakcji i filtr');
        cy.contains('Wealth Securities Dynamic Loans (WSDL)').should('be.visible');
        cy.contains('Approved').should('be.visible');
        cy.get('#newAccountId').click();
        cy.get("select[name='month']").select('marca');
        cy.get("select[name='transactionType']").select('Debit');
        cy.xpath("//input[@value='Go']").click();
        cy.contains('No transactions found.').should('be.visible');
        cy.allure().endStep();

        cy.allure().startStep('About Us i Services');
        cy.xpath("//ul[@class='leftmenu']//a[text()='About Us']").click();
        cy.xpath("//a[text()='www.parasoft.com']")
            .invoke('attr', 'href')
            .then((href) => { cy.log('Link href: ' + href); });
        cy.xpath("//ul[@class='leftmenu']//a[text()='Services']").click();
        cy.contains('Bookstore').should('be.visible');
        cy.scrollTo('top');
        cy.allure().endStep();

        cy.allure().startStep('Kontakt przez formularz w Admin Page');
        cy.xpath("//a[text()='Admin Page']").click();
        cy.xpath("//a[text()='contact']").click();
        cy.get('#name').type('Kazimierz');
        cy.get('#email').type('s291202@pjwstk.edu.pl');
        cy.get('#phone').type('888123123');
        const tresc = `Szanowni Państwo,

Zwracam się z uprzejmą prośbą o przesłanie szczegółowych informacji dotyczących mojego rachunku osobistego, w szczególności:

aktualnego salda,
ostatnich pięciu transakcji,
dostępnych opcji oszczędnościowych.

Proszę także o informację, czy istnieje możliwość uruchomienia dodatkowej karty debetowej do mojego konta.

Z góry dziękuję za pomoc i oczekuję na odpowiedź w najbliższym możliwym terminie.

Z poważaniem,
Jan Kowalski`;
        cy.get('#message').type(tresc);
        cy.xpath("//input[@value='Send to Customer Care']").click();
        cy.allure().endStep();
    });
});