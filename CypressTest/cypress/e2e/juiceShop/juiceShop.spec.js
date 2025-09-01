describe('E2E Test - OWASP Juice Shop', () => {
    const email = `user${Date.now()}@test.com`;
    const password = 'Test123!';

    it('Register, login, add to cart, checkout', () => {
        cy.allure().epic('Juice Shop E2E');
        cy.allure().feature('Full Checkout Flow');
        cy.allure().story('User can register, login and buy product');
        cy.allure().owner('TwojeImie');
        cy.allure().severity('critical');
        cy.allure().description('Registration, login, add Apple Juice to basket, checkout (address, delivery, card), and verify confirmation.');

        cy.allure().startStep('Open application');
        cy.visit('http://localhost:3000');
        cy.log('Step 1: Opened Juice Shop');
        cy.allure().endStep();

        cy.allure().startStep('Close welcome banner');
        cy.get('button[aria-label="Close Welcome Banner"]').click();
        cy.log('Step 2: Closed welcome banner');
        cy.allure().endStep();

        cy.allure().startStep('Navigate to login view');
        cy.get('#navbarAccount').click();
        cy.get('#navbarLoginButton').click();
        cy.log('Step 3: Opened login page');
        cy.allure().endStep();

        cy.allure().startStep('Handle overlay (Me want it! / Force reload)');
        cy.xpath("//a[normalize-space(text())='Me want it!']").click();
        cy.log('Step 3a: Clicked Me want it!');
        cy.xpath("//*[normalize-space(text())='Force page reload']").click({ force: true });
        cy.log('Step 3a: Clicked Force page reload');
        cy.allure().endStep();

        cy.allure().startStep('Register new user');
        cy.contains('Not yet a customer?').click();
        cy.log('Step 4: Opened registration form');
        cy.get('#emailControl').type(email);
        cy.get('#passwordControl').type(password);
        cy.get('#repeatPasswordControl').type(password);
        cy.get("mat-select[name='securityQuestion']").click();
        cy.contains('Your favorite book?').click();
        cy.get('#securityAnswerControl').type('Juice');
        cy.get('#registerButton').click();
        cy.log(`Step 4: Registered new user ${email}`);
        cy.allure().endStep();

        cy.allure().startStep('Login with created account');
        cy.get('#email').type(email);
        cy.get('#password').type(password);
        cy.get('#loginButton').click();
        cy.log('Step 5: Logged in');
        cy.allure().endStep();

        cy.allure().startStep('Add Apple Juice to basket');
        cy.contains('mat-card', 'Apple Juice (1000ml)').within(() => {
            cy.get('button').click();
        });
        cy.log('Step 6: Added Apple Juice to basket');
        cy.allure().endStep();

        cy.allure().startStep('Go to basket and start checkout');
        cy.get('button[routerlink="/basket"]').click();
        cy.contains('Checkout').click();
        cy.log('Step 7: Went to checkout');
        cy.allure().endStep();

        cy.allure().startStep('Add shipping address');
        cy.contains('Add New Address').click();
        cy.get('input[placeholder="Please provide a country."]').type('Poland');
        cy.get('input[placeholder="Please provide a name."]').type('Test User');
        cy.get('input[placeholder="Please provide a mobile number."]').type('123456789');
        cy.get('input[placeholder="Please provide a ZIP code."]').type('00-001');
        cy.get('textarea[placeholder="Please provide an address."]').type('Test Street 1');
        cy.get('input[placeholder="Please provide a city."]').type('Warsaw');
        cy.get('input[placeholder="Please provide a state."]').type('Mazowieckie');
        cy.contains('Submit').click();
        cy.log('Step 8: Added shipping address');

        cy.allure().startStep('Select address and continue');
        cy.get('mat-radio-button').first().click();
        cy.contains('Continue').click();
        cy.log('Step 9: Selected address');
        cy.allure().endStep();

        cy.allure().startStep('Choose delivery option');
        cy.contains('One Day Delivery').click();
        cy.contains('Continue').click();
        cy.log('Step 10: Selected delivery method');
        cy.allure().endStep();

        cy.allure().startStep('Add payment card');
        cy.contains('Add a credit or debit card').click();
        cy.xpath("//*[@id='mat-input-17']").type("Dominik");
        cy.xpath("//input[@type='number']").type("4444555566667777");
        cy.xpath("//select").first().select("12");
        cy.xpath("//select").eq(1).select("2080");
        cy.xpath("//span[normalize-space(text())='Submit']").click();
        cy.xpath("//div[@class='mdc-radio']").click();
        cy.wait(5000);
        cy.xpath("//span[normalize-space(text())='Continue']").click();
        cy.log('Step 11: Added payment card');
        cy.allure().endStep();

        cy.allure().startStep('Place order');
        cy.contains('Place your order and pay').click();
        cy.log('Step 12: Placed order');
        cy.allure().endStep();

        cy.allure().startStep('Verify order confirmation');
        cy.contains('Thank you for your purchase!').should('be.visible');
        cy.log('Step 13: Order confirmation visible');
        cy.allure().endStep();
    });
});