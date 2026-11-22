import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Route } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import { SECOND_STOP, mockVendorApi, problem } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);
const VENDOR_ROUTES = ['/p', '/p/jadwal', '/p/riwayat', '/p/atur', `/p/lapor/${SECOND_STOP}`];

test('today shows the current stop with large actions', { tag: '@smoke' }, async ({ page }) => {
	await mockVendorApi(page);
	await page.goto('/p');

	await expect(page.getByRole('heading', { level: 2, name: 'Lokbin Tebet Timur' })).toBeVisible();
	const maps = page.getByRole('link', { name: messages['vendor.stop.openMaps'] });
	await expect(maps).toHaveAttribute('href', /google\.com\/maps/);
	expect((await maps.boundingBox())?.height).toBeGreaterThanOrEqual(56);
});

for (const path of VENDOR_ROUTES) {
	test(`${path} has no serious or critical axe violations`, async ({ page }) => {
		await mockVendorApi(page);
		await page.goto(path);
		await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
		const { violations } = await new AxeBuilder({ page }).analyze();
		expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
	});
}

test('/p in the dark theme has no serious or critical axe violations', async ({ page }) => {
	await page.addInitScript(() => {
		localStorage.setItem('mangkal-theme', 'dark');
	});
	await mockVendorApi(page);
	await page.goto('/p');
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
	const { violations } = await new AxeBuilder({ page }).analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
});

test('a quiet stop is reported with a reason in two taps', async ({ page }) => {
	const calls = await mockVendorApi(page);
	await page.goto(`/p/lapor/${SECOND_STOP}`);

	await page.getByRole('button', { name: new RegExp(messages['report.SEPI']) }).click();
	await page.getByRole('button', { name: new RegExp(messages['reason.BANYAK_SAINGAN']) }).click();

	await expect(page.getByRole('status').getByText(messages['vendor.thanks.reason'])).toBeVisible();
	expect(
		calls.filter((call) => call.method !== 'GET').map((call) => [call.method, call.body])
	).toEqual([
		['POST', { planStopId: SECOND_STOP, value: 'SEPI' }],
		['PATCH', { reason: 'BANYAK_SAINGAN' }]
	]);
});

test('a report pressed offline waits and is sent once', { tag: '@ec-25' }, async ({ page }) => {
	const calls = await mockVendorApi(page);
	await page.goto('/p');
	await page.getByRole('link', { name: /Ujung Gang Mawar/i }).click();
	await expect(page.getByRole('group', { name: messages['vendor.report.group'] })).toBeVisible();

	const offline = (route: Route) => route.abort('internetdisconnected');
	await page.route('**/api/v1/me/reports', offline);
	await page.getByRole('button', { name: new RegExp(messages['report.RAMAI']) }).click();
	await page.getByRole('link', { name: messages['vendor.thanks.back'] }).click();
	await expect(page.getByText(messages['vendor.offline.queuedHint'])).toBeVisible();

	await page.unroute('**/api/v1/me/reports', offline);
	await page.evaluate(() => window.dispatchEvent(new Event('online')));
	await expect(page.getByText(messages['vendor.offline.queuedHint'])).toBeHidden();
	expect(calls.filter((call) => call.method === 'POST')).toHaveLength(1);
});

test('day off asks for confirmation and cancels the plan', async ({ page }) => {
	const calls = await mockVendorApi(page);
	await page.goto('/p');

	await page.getByRole('button', { name: messages['vendor.sheet.open'] }).click();
	await page.getByRole('button', { name: new RegExp(messages['vendor.sheet.dayOff']) }).click();
	await expect(
		page.getByRole('heading', { name: messages['vendor.sheet.confirmDayOff'] })
	).toBeVisible();
	await page.getByRole('button', { name: messages['vendor.sheet.yesDayOff'] }).click();
	await page.getByRole('button', { name: messages['vendor.sheet.close'] }).click();

	await expect(
		page.getByRole('heading', { name: messages['vendor.state.dayOffTitle'] })
	).toBeVisible();
	expect(calls.some((call) => call.path === '/api/v1/me/day-off')).toBe(true);
});

test('the last plan stays readable without signal', async ({ page }) => {
	await mockVendorApi(page);
	await page.goto('/p');
	await expect(page.getByRole('heading', { level: 2, name: 'Lokbin Tebet Timur' })).toBeVisible();

	await page.route('**/api/v1/me/plan', (route) => route.abort('internetdisconnected'));
	await page.reload();

	await expect(page.getByText(messages['vendor.offline.title'])).toBeVisible();
	await expect(page.getByRole('heading', { level: 2, name: 'Lokbin Tebet Timur' })).toBeVisible();
});

test('an expired session tells the vendor how to come back', async ({ page }) => {
	await mockVendorApi(page);
	await page.route('**/api/v1/me/plan', (route) => route.fulfill(problem(401, 'UNAUTHENTICATED')));
	await page.goto('/p');

	await expect(
		page.getByRole('heading', { name: messages['vendor.state.expiredTitle'] })
	).toBeVisible();
});

test('before the plan is made the vendor sees when it arrives', async ({ page }) => {
	await mockVendorApi(page);
	await page.route('**/api/v1/me/plan', (route) => route.fulfill(problem(404, 'NOT_FOUND')));
	await page.goto('/p');

	await expect(
		page.getByRole('heading', { name: messages['vendor.state.noPlanTitle'] })
	).toBeVisible();
});

test('work hours shorter than one hour cannot be saved', { tag: '@ec-04' }, async ({ page }) => {
	await mockVendorApi(page);
	await page.goto('/p/atur');

	await page.getByRole('button', { name: messages['vendor.settings.editHours'] }).click();
	await page.getByLabel(messages['vendor.settings.start']).fill('06:00');
	await page.getByLabel(messages['vendor.settings.end']).fill('06:30');

	await expect(page.getByText(messages['vendor.settings.hoursTooShort'])).toBeVisible();
	await expect(page.getByRole('button', { name: messages['vendor.settings.save'] })).toBeDisabled();
});
