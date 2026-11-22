import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import { mockSimApi } from './sim-api-mock';
import { mockVendorApi } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);
const MAIN_STOPS = 5;

async function startAs(page: Page, name: RegExp) {
	await page.goto('/coba');
	await page.getByRole('button', { name }).click();
	await expect(page.getByText(/Jadwal hari ini sudah dibuat/)).toBeVisible();
}

function clockButton(page: Page, caption: string) {
	return page.getByRole('button', { name: new RegExp(caption) });
}

test('a simulated morning reaches a report in a few taps', { tag: '@smoke' }, async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Pak Darto/);
	await expect(page.getByText(messages['coba.badge'], { exact: true })).toBeVisible();

	await clockButton(page, messages['coba.clock.MORNING']).click();
	await expect(page.getByText(/Selamat pagi, Pak Darto/)).toBeVisible();
	await page.getByRole('button', { name: 'Dengarkan' }).last().click();
	await expect(page.getByRole('button', { name: messages['coba.audio.play'] })).toBeVisible();

	await clockButton(page, messages['coba.clock.STOP_END']).click();
	await expect(page.getByText(/Tadi di depan SD Tebet Barat 01 bagaimana, Pak\?/)).toBeVisible();
	await page.getByRole('button', { name: 'Ramai' }).last().click();
	await expect(page.getByText(/Laporan ini membantu pedagang lain/)).toBeVisible();

	const route = page.getByRole('region', { name: messages['coba.route.title'] });
	await expect(route.getByText('depan SD Tebet Barat 01')).toBeVisible();
	await expect(route.getByText(messages['coba.route.why']).first()).toBeVisible();
});

test('/coba has no serious or critical axe violations', async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Bu Narti/);
	await clockButton(page, messages['coba.clock.MORNING']).click();
	await expect(page.getByText(/Selamat pagi, Bu Narti/)).toBeVisible();

	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});

test('a quiet report asks why in up to two steps', async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Pak Darto/);
	await clockButton(page, messages['coba.clock.STOP_END']).click();
	await page.getByRole('button', { name: 'Sepi' }).last().click();
	await page.getByRole('button', { name: 'Alasan lain' }).click();
	await page.getByRole('button', { name: 'Hujan' }).click();
	await expect(page.getByText(/Alasannya sudah dicatat/)).toBeVisible();
});

test('sharing a location asks whether the vendor sells there', async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Mas Rian/);
	await page.getByRole('button', { name: messages['coba.composer.location'] }).click();
	await expect(page.getByText(messages['coba.in.location'])).toBeVisible();
	await expect(page.getByRole('button', { name: 'Saya jualan di sini' })).toBeVisible();
});

test('too many sessions show a friendly limit message', { tag: '@ec-23' }, async ({ page }) => {
	await mockSimApi(page, { limited: true });
	await page.goto('/coba');
	await page.getByRole('button', { name: /Pak Darto/ }).click();
	await expect(page.getByRole('heading', { name: messages['coba.limited.title'] })).toBeVisible();
});

test('passing the last stop ends the day with a summary', { tag: '@ec-24' }, async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Pak Darto/);
	const summary = page.getByRole('heading', { name: messages['coba.summary.title'] });
	const stopEnd = clockButton(page, messages['coba.clock.STOP_END']);
	const asked = page.getByText(/bagaimana, Pak\?/);
	for (let stop = 1; stop <= MAIN_STOPS; stop += 1) {
		await stopEnd.click();
		await expect(asked).toHaveCount(stop);
	}
	await expect(summary).toBeVisible();
	await expect(stopEnd).toBeDisabled();

	await page.getByRole('button', { name: messages['coba.restart'] }).last().click();
	await expect(summary).toBeHidden();
	await expect(page.getByText(/Jadwal hari ini sudah dibuat/)).toBeVisible();
});

test('the elderly mode opens as the demo vendor', async ({ page }) => {
	await mockSimApi(page);
	await startAs(page, /Pak Darto/);
	await mockVendorApi(page);
	await page.getByRole('button', { name: messages['coba.openVendor'] }).first().click();
	await page.waitForURL('**/p');
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
});

test('/coba in the dark theme has no serious or critical axe violations', async ({ page }) => {
	await page.addInitScript(() => {
		localStorage.setItem('mangkal-theme', 'dark');
	});
	await mockSimApi(page);
	await startAs(page, /Pak Darto/);
	await clockButton(page, messages['coba.clock.MORNING']).click();
	await expect(page.getByText(/Selamat pagi, Pak Darto/)).toBeVisible();

	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});
