import { browser } from 'k6/browser';
import { check } from 'k6';

export const options = {
  scenarios: {
    ui: {
      executor: 'shared-iterations',
      vus: 1,
      iterations: 1,
      maxDuration: '1m',
      options: {
        browser: {
          type: 'chromium',
        },
      },
    },
  },
  thresholds: {
    checks: ['rate==1.0'],
  },
};

export default async function () {
  const baseUrl = __ENV.BASE_URL || 'https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net';
  const page = await browser.newPage();

  try {
    await page.goto(baseUrl, { waitUntil: 'networkidle' });

    await page.getByLabel('Y-axis — Systolic').fill('125');
    await page.getByLabel('X-axis — Diastolic').fill('75');
    await page.getByRole('button', { name: 'Submit' }).click();

    const result = await page.locator('.mt-2 span').textContent();

    check(result.trim(), {
      'pre-high category is displayed': (text) => text === 'Pre-High Blood Pressure',
    });
  } finally {
    await page.close();
  }
}
