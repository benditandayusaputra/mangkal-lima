import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import cellExample from '../../../docs/api/examples/map-cell.json' with { type: 'json' };
import heatExample from '../../../docs/api/examples/map-heat.json' with { type: 'json' };
import metaExample from '../../../docs/api/examples/map-meta.json' with { type: 'json' };
import messages from '../src/lib/i18n/id.json' with { type: 'json' };

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);
const TOP_ROWS = 10;

const SIGNED_IN = {
	id: 'u1',
	role: 'COMPANION',
	displayName: 'Rina',
	hasPasskey: true,
	passkeyRequired: false
};

async function signIn(page: Page): Promise<void> {
	await page.route('**/api/v1/auth/me', (route) => route.fulfill({ json: SIGNED_IN }));
}

async function mockMapApi(page: Page): Promise<{ heatRequests: () => number }> {
	let heatCount = 0;
	await signIn(page);
	await page.route('**/api/v1/map/meta', (route) => route.fulfill({ json: metaExample.body }));
	await page.route('**/api/v1/map/heat?**', (route) => {
		heatCount++;
		return route.fulfill({ json: heatExample.body });
	});
	await page.route('**/api/v1/map/cells/**', (route) => route.fulfill({ json: cellExample.body }));
	await page.route('https://tiles.openfreemap.org/**', (route) => route.abort());
	return { heatRequests: () => heatCount };
}

function explainButton(page: Page, rank: number) {
	return page.getByRole('button', {
		name: messages['map.table.explainLabel'].replace('{{rank}}', String(rank)),
		exact: true
	});
}

test(
	'map lists the top cells and explains one with the keyboard',
	{ tag: '@smoke' },
	async ({ page }) => {
		await mockMapApi(page);
		await page.goto('/peta');

		await expect(page.locator('#sel-teratas tbody tr')).toHaveCount(TOP_ROWS);
		await explainButton(page, 1).focus();
		await page.keyboard.press('Enter');

		const panel = page.getByRole('region', { name: messages['map.cell.title'] });
		await expect(panel.getByText(String(cellExample.body.score), { exact: true })).toBeVisible();
		await expect(panel.getByText(cellExample.body.reasons[0] ?? '')).toBeVisible();
		await expect(panel.getByText(messages['confidence.DIDUKUNG_LAPORAN'])).toBeVisible();
	}
);

test('map has no serious or critical axe violations', async ({ page }) => {
	await mockMapApi(page);
	await page.goto('/peta');
	await expect(page.locator('#sel-teratas tbody tr')).toHaveCount(TOP_ROWS);

	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});

test('moving the hour slider quickly loads the heat map once', async ({ page }) => {
	const api = await mockMapApi(page);
	await page.goto('/peta');
	await expect(page.locator('#sel-teratas tbody tr')).toHaveCount(TOP_ROWS);
	const before = api.heatRequests();

	const slider = page.getByRole('slider');
	await slider.focus();
	await page.keyboard.press('Home');
	await page.keyboard.press('ArrowRight');
	await page.keyboard.press('ArrowRight');

	await expect(slider).toHaveAttribute('aria-valuetext', 'jam dua malam');
	await expect.poll(() => api.heatRequests()).toBe(before + 1);
});

test('guests see a blurred map that asks them to sign in', async ({ page }) => {
	await mockMapApi(page);
	await page.unroute('**/api/v1/auth/me');
	await page.route('**/api/v1/auth/me', (route) =>
		route.fulfill({
			status: 401,
			contentType: 'application/problem+json',
			json: { status: 401, code: 'UNAUTHENTICATED' }
		})
	);
	await page.goto('/peta');
	await expect(page.getByRole('heading', { level: 1, name: messages['map.title'] })).toBeVisible();
	await expect(
		page.getByRole('heading', { level: 2, name: messages['map.locked.title'] })
	).toBeVisible();
	await expect(page.locator('aside')).toHaveAttribute('inert', '');
	await expect(explainButton(page, 1)).toHaveCount(0);
	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
	await page.getByRole('link', { name: messages['nav.signIn'] }).last().click();
	await page.waitForURL('**/masuk?next=%2Fpeta');
});

test('map shows a retry action when the API fails', async ({ page }) => {
	await signIn(page);
	await page.route('**/api/v1/map/meta', (route) =>
		route.fulfill({
			status: 503,
			contentType: 'application/problem+json',
			json: { status: 503, code: 'UPSTREAM_UNAVAILABLE' }
		})
	);
	await page.goto('/peta');

	await expect(page.getByRole('alert')).toContainText(messages['errors.generic']);
	await expect(page.getByRole('button', { name: messages['action.retry'] })).toBeVisible();
});

test('landing does not download the map library', async ({ page }) => {
	const scripts: string[] = [];
	page.on('response', (response) => {
		if (response.url().endsWith('.js')) scripts.push(response.url());
	});
	await page.goto('/');
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();

	const bodies = await Promise.all(
		scripts.map(async (url) => (await page.request.get(url)).text())
	);
	expect(bodies.some((body) => body.includes('maplibregl'))).toBe(false);
});

test('simulator placeholder has no serious or critical axe violations', async ({ page }) => {
	await page.goto('/coba');
	await expect(page.getByRole('heading', { level: 1, name: messages['coba.title'] })).toBeVisible();
	const { violations } = await new AxeBuilder({ page }).analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});
