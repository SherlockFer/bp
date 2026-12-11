const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
  testDir: './tests',
  timeout: 30_000,
  expect: { timeout: 10_000 },
  fullyParallel: false,
  reporter: [['list'], ['html', { outputFolder: 'test-results', open: 'never' }]],
  use: {
    baseURL: process.env.BASE_URL || 'https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net',
    headless: true,
    trace: 'retain-on-failure',
  },
});
