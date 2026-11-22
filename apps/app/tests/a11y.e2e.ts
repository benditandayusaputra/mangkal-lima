import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import {
	ADMIN,
	COMPANION,
	DARTO_ID,
	EXPIRED_TOKEN,
	mockAuthApi,
	type MockUser
} from './auth-api-mock';
import { SECOND_STOP, mockVendorApi } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);

interface Area {
	readonly user?: MockUser;
	readonly vendor?: boolean;
	readonly paths: readonly string[];
}

const AREAS: readonly Area[] = [
	{
		paths: ['/', '/peta', '/tentang-data', '/privasi', '/masuk', '/daftar', `/m/${EXPIRED_TOKEN}`]
	},
	{ vendor: true, paths: ['/p/jadwal', '/p/riwayat', '/p/atur', `/p/lapor/${SECOND_STOP}`] },
	{
		user: COMPANION,
		paths: ['/pendamping', '/pendamping/baru', `/pendamping/${DARTO_ID}`, '/akun']
	},
	{
		user: ADMIN,
		paths: ['/admin', '/admin/titik', '/admin/acara', '/admin/laporan', '/admin/evaluasi']
	}
];

async function expectAccessible(page: Page): Promise<void> {
	await expect(page).toHaveTitle(/Mangkal/);
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
	await expect(page.locator('[aria-hidden="true"].animate-pulse')).toHaveCount(0);
	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
}

for (const area of AREAS) {
	for (const path of area.paths) {
		test(`${path} in the dark theme has no serious or critical axe violations`, async ({
			page
		}) => {
			await page.addInitScript(() => {
				localStorage.setItem('mangkal-theme', 'dark');
			});
			await page.emulateMedia({ reducedMotion: 'reduce' });
			if (area.vendor) await mockVendorApi(page);
			else await mockAuthApi(page, area.user);
			await page.goto(path);
			await expectAccessible(page);
		});
	}
}

test('an unknown page explains itself in both themes', async ({ page }) => {
	await page.goto('/halaman-yang-tidak-ada');
	await expect(
		page.getByRole('heading', { level: 1, name: messages['errors.pageNotFound'] })
	).toBeVisible();
	await expectAccessible(page);
	await page.evaluate(() => {
		document.documentElement.setAttribute('data-theme', 'dark');
	});
	await expectAccessible(page);
});

test('a companion signs in with the keyboard only', async ({ page }) => {
	await mockAuthApi(page);
	await page.goto('/masuk');
	await page.locator('#email summary').focus();
	await page.keyboard.press('Enter');
	await page.keyboard.press('Tab');
	await expect(page.getByLabel(messages['auth.email'])).toBeFocused();
	await page.keyboard.type('sari@example.org');
	await page.keyboard.press('Tab');
	await page.keyboard.type('rahasia-sari-123');
	await page.keyboard.press('Enter');
	await page.waitForURL('**/pendamping');
});

test('a vendor reports a stop with the keyboard only', async ({ page }) => {
	await mockVendorApi(page);
	await page.goto(`/p/lapor/${SECOND_STOP}`);
	const ramai = page.getByRole('button', { name: new RegExp(messages['report.RAMAI']) });
	await ramai.focus();
	await page.keyboard.press('Enter');
	await expect(page.getByRole('status').getByText(/membantu pedagang lain/)).toBeVisible();
});

test('reduced motion turns off the loading shimmer', async ({ page }) => {
	await page.emulateMedia({ reducedMotion: 'reduce' });
	await mockAuthApi(page, ADMIN);
	await page.route('**/api/v1/admin/metrics', () => undefined);
	await page.goto('/admin');
	const skeleton = page.locator('.animate-pulse').first();
	await expect(skeleton).toBeVisible();
	const duration = await skeleton.evaluate(
		(element) => getComputedStyle(element).animationDuration
	);
	expect(Number.parseFloat(duration)).toBeLessThan(0.01);
});
