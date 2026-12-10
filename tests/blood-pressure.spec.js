const { test, expect } = require('@playwright/test');

for (const [name, systolic, diastolic, category] of [
  ['low', '85', '55', 'Low Blood Pressure'],
  ['ideal', '100', '60', 'Ideal Blood Pressure'],
  ['pre-high', '125', '75', 'Pre-High Blood Pressure'],
  ['high', '150', '85', 'High Blood Pressure'],
]) {
  test(`calculates ${name} blood pressure`, async ({ page }) => {
    await page.goto('/');

    await page.getByLabel('Y-axis — Systolic').fill(systolic);
    await page.getByLabel('X-axis — Diastolic').fill(diastolic);
    await page.getByRole('button', { name: 'Submit' }).click();

    await expect(page.locator('.mt-2').getByText(category, { exact: true })).toBeVisible();
  });
}
