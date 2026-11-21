import AxeBuilder from '@axe-core/playwright';
import { expect, test } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);

test('landing has no serious or critical axe violations', { tag: '@smoke' }, async ({ page }) => {
	await page.goto('/');
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
	const { violations } = await new AxeBuilder({ page }).analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});

test('skip link moves focus to the main content', async ({ page }) => {
	await page.goto('/');
	await page.keyboard.press('Tab');
	await expect(page.getByRole('link', { name: messages['a11y.skipLink'] })).toBeFocused();
	await page.keyboard.press('Enter');
	await expect(page.locator('#main')).toBeFocused();
});

test('client navigation moves focus to the page heading', async ({ page }) => {
	await page.goto('/');
	await page.getByRole('link', { name: messages['nav.privacy'] }).click();
	await expect(
		page.getByRole('heading', { level: 1, name: messages['privacy.title'] })
	).toBeFocused();
});
