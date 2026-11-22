import AxeBuilder from '@axe-core/playwright';
import { expect, test } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);

test('landing has no serious or critical axe violations', { tag: '@smoke' }, async ({ page }) => {
	await page.emulateMedia({ reducedMotion: 'reduce' });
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
	await page.waitForLoadState('networkidle');
	await page.getByRole('link', { name: messages['nav.privacy'] }).click();
	await expect(
		page.getByRole('heading', { level: 1, name: messages['privacy.title'] })
	).toBeFocused();
});

test('sections fade in as the visitor scrolls down', async ({ page }) => {
	await page.goto('/');
	const heading = page.getByRole('heading', { level: 2, name: messages['landing.heat.title'] });
	const block = heading.locator('..');
	await expect(block).toHaveAttribute('data-reveal', 'hidden');

	await heading.scrollIntoViewIfNeeded();
	await expect(block).toHaveAttribute('data-reveal', 'shown');
});

test('reduced motion shows every section without animation', async ({ page }) => {
	await page.emulateMedia({ reducedMotion: 'reduce' });
	await page.goto('/');
	await expect(page.locator('[data-reveal]')).toHaveCount(0);
	await expect(
		page.getByRole('heading', { level: 2, name: messages['landing.results.title'] })
	).toBeVisible();
});

test('the theme toggle switches to dark and remembers it', async ({ page }) => {
	await page.goto('/');
	await page.waitForLoadState('networkidle');
	await page.getByRole('button', { name: messages['theme.dark'] }).click();
	await expect(page.locator('html')).toHaveAttribute('data-theme', 'dark');

	await page.reload();
	await expect(page.locator('html')).toHaveAttribute('data-theme', 'dark');
	await expect(page.getByRole('button', { name: messages['theme.dark'] })).toHaveAttribute(
		'aria-pressed',
		'true'
	);
});

test('dark landing has no serious or critical axe violations', async ({ page }) => {
	await page.addInitScript(() => {
		localStorage.setItem('mangkal-theme', 'dark');
	});
	await page.emulateMedia({ reducedMotion: 'reduce' });
	await page.goto('/');
	await expect(page.locator('html')).toHaveAttribute('data-theme', 'dark');
	const { violations } = await new AxeBuilder({ page }).analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});
