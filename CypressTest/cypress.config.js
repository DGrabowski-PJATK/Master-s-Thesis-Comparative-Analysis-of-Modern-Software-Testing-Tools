const { defineConfig } = require('cypress');
const allureWriter = require('@shelex/cypress-allure-plugin/writer'); // ✅ writer zamiast /plugin

module.exports = defineConfig({
    e2e: {
        setupNodeEvents(on, config) {
            allureWriter(on, config); // zapisuje wyniki do allure-results
            return config;
        },
        baseUrl: 'http://localhost:3000',
        specPattern: 'cypress/e2e/**/*.{cy,spec}.{js,ts}',
        video: true,
    },
    env: {
        allure: true,
        allureResultsPath: 'allure-results',
        // allureAttachRequests: true,
    },
    screenshotsFolder: 'cypress/screenshots',
    videosFolder: 'cypress/videos',
});