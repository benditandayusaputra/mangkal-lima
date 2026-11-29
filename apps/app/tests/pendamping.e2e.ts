import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import { COMPANION, DARTO_ID, mockAuthApi } from './auth-api-mock';
import { problem } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);
const HOME = { latitude: -6.2297, longitude: 106.8532 };

async function expectNoBlockingViolations(page: Page): Promise<void> {
	await expect(page).toHaveTitle(/Mangkal/);
	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
}

test('the vendor list shows today and passkey status', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.goto('/pendamping');
	await expect(page.getByText(messages['companion.status.DAY_OFF'])).toBeVisible();
	await expect(page.getByText(messages['companion.passkey.no'])).toBeVisible();
	await expectNoBlockingViolations(page);
	await page.evaluate(() => {
		document.documentElement.setAttribute('data-theme', 'dark');
	});
	await expectNoBlockingViolations(page);
});

test('an empty list explains the next step', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.route(/\/api\/v1\/companion\/vendors\?/, (route) =>
		route.fulfill({ json: { items: [], total: 0 } })
	);
	await page.goto('/pendamping');
	await expect(page.getByText(messages['companion.empty'])).toBeVisible();
	await expect(page.getByRole('link', { name: messages['companion.add'] })).toBeVisible();
});

test(
	'a companion registers a vendor with consent',
	{ tag: '@smoke' },
	async ({ page, context }) => {
		await context.grantPermissions(['geolocation']);
		await context.setGeolocation(HOME);
		const auth = await mockAuthApi(page, COMPANION);
		await page.goto('/pendamping/baru');
		await expectNoBlockingViolations(page);

		await page.getByRole('button', { name: /Daftarkan/ }).click();
		await expect(page.getByRole('alert')).toHaveText(messages['errors.validationFailed']);
		await expect(page.getByText(messages['companion.form.error.consent'])).toBeVisible();

		await page.getByLabel(messages['companion.form.nickname']).fill('Pak Darto');
		await page.getByText(messages['product.KOPI'], { exact: true }).click();
		await page.getByText(messages['vehicle.SEPEDA'], { exact: true }).click();
		await page.getByText(messages['age.AGE_60_PLUS'], { exact: true }).click();
		await page.getByRole('button', { name: messages['companion.form.homeHere'] }).click();
		await expect(page.getByText(messages['companion.form.homeSet'])).toBeVisible();
		await page.getByLabel(messages['companion.form.phone']).fill('0812 3456 7890');
		await page.getByLabel(messages['companion.form.consentWhatsapp']).check();
		await page.getByLabel(messages['companion.form.consentData']).check();
		await page.getByRole('button', { name: 'Daftarkan Pak Darto' }).click();

		await expect(page.getByText(messages['companion.detail.registered'])).toBeVisible();
		const sent = auth.calls.find(
			(call) => call.method === 'POST' && call.path === '/api/v1/companion/vendors'
		);
		expect(sent?.body).toMatchObject({
			nickname: 'Pak Darto',
			product: 'KOPI',
			waPhone: '+6281234567890',
			home: { lat: HOME.latitude, lng: HOME.longitude },
			consentDataProcessing: true,
			consentWhatsapp: true
		});
	}
);

test('the detail page sends a login link and shows the QR', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}`);
	await expect(page.getByRole('heading', { level: 1, name: 'Pak Darto' })).toBeVisible();
	await expectNoBlockingViolations(page);

	await page.getByRole('button', { name: messages['companion.link.send'] }).click();
	await expect(page.getByText(messages['companion.link.sent'])).toBeVisible();
	await page.getByRole('button', { name: messages['companion.link.qr'] }).click();
	await expect(page.getByRole('img', { name: /Kode QR tautan masuk Pak Darto/ })).toBeVisible();
	await expectNoBlockingViolations(page);
});

test("the detail page previews tomorrow's plan", async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}`);
	expect(auth.calls.some((call) => call.path.endsWith('/plan/preview'))).toBe(false);
	await page.getByRole('button', { name: messages['companion.plan.tomorrow'] }).click();
	await expect(
		page.getByRole('heading', { level: 2, name: messages['companion.plan.tomorrowTitle'] })
	).toBeVisible();
	await expect(page.getByText(messages['companion.plan.estimate'])).toBeVisible();
	await expectNoBlockingViolations(page);
	await page.getByRole('button', { name: messages['companion.plan.today'] }).click();
	await expect(
		page.getByRole('heading', { level: 2, name: messages['companion.plan.title'] })
	).toBeVisible();
});

test('tomorrow off work says so', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.route('**/api/v1/companion/vendors/*/plan/preview', (route) =>
		route.fulfill(problem(404, 'NOT_FOUND'))
	);
	await page.goto(`/pendamping/${DARTO_ID}`);
	await page.getByRole('button', { name: messages['companion.plan.tomorrow'] }).click();
	await expect(page.getByText(messages['companion.plan.tomorrowOff'])).toBeVisible();
});

test('a lost phone can have its passkeys revoked', { tag: '@ec-32' }, async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}`);
	await page.getByRole('button', { name: messages['companion.revoke.action'] }).click();
	await page.getByRole('button', { name: messages['companion.revoke.yes'] }).click();
	await expect(page.getByText(messages['companion.revoke.done'])).toBeVisible();
	expect(
		auth.calls.some((call) => call.method === 'DELETE' && call.path.endsWith('/passkeys'))
	).toBe(true);
});

test('a companion withdraws consent for a vendor', async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}`);
	await page.getByRole('button', { name: messages['companion.consent.action'] }).click();
	const yes = page.getByRole('button', { name: messages['companion.consent.yes'] });
	await expect(yes).toBeDisabled();
	await page
		.getByLabel(messages['companion.consent.acknowledge'].split('{{name}}')[0] ?? '')
		.check();
	await yes.click();
	await page.waitForURL(/\/pendamping$/);
	await expect(page.getByText(messages['companion.consent.done'])).toBeVisible();
	expect(
		auth.calls.some(
			(call) => call.method === 'DELETE' && call.path.endsWith(`/companion/vendors/${DARTO_ID}`)
		)
	).toBe(true);
});

test('a companion edits the vendor settings', async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}`);
	await page.getByRole('link', { name: messages['companion.edit.open'] }).click();
	await expect(
		page.getByRole('heading', { level: 1, name: messages['companion.edit.title'] })
	).toBeVisible();
	await expect(page.getByLabel(messages['companion.form.nickname'])).toHaveValue('Pak Darto');
	await expectNoBlockingViolations(page);

	await page.getByLabel(messages['companion.form.start']).fill('07:00');
	await page.getByLabel(messages['companion.form.end']).fill('16:00');
	await page.getByLabel(messages['companion.edit.reminders']).uncheck();
	await page.getByRole('button', { name: messages['companion.edit.submit'] }).click();

	await expect(page.getByText(messages['companion.edit.saved'])).toBeVisible();
	const sent = auth.calls.find((call) => call.method === 'PATCH');
	expect(sent?.path).toBe(`/api/v1/companion/vendors/${DARTO_ID}`);
	expect(sent?.body).toMatchObject({
		nickname: 'Pak Darto',
		workStart: '07:00',
		workEnd: '16:00',
		remindersEnabled: false,
		waPhone: '+6281234567890'
	});
});

test('a companion removes the WhatsApp number and consent', async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}/ubah`);
	await expect(page.getByLabel(messages['companion.form.consentWhatsapp'])).toBeChecked();
	await page.getByLabel(messages['companion.form.phone']).fill('');
	await page.getByLabel(messages['companion.form.consentWhatsapp']).uncheck();
	await page.getByRole('button', { name: messages['companion.edit.submit'] }).click();

	await expect(page.getByText(messages['companion.edit.saved'])).toBeVisible();
	const sent = auth.calls.find((call) => call.method === 'PATCH');
	expect(sent?.body).toMatchObject({ removeWaPhone: true, consentWhatsapp: false });
	expect(sent?.body).not.toHaveProperty('waPhone');
});

test('a kept number still needs WhatsApp consent', async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto(`/pendamping/${DARTO_ID}/ubah`);
	await page.getByLabel(messages['companion.form.consentWhatsapp']).uncheck();
	await page.getByRole('button', { name: messages['companion.edit.submit'] }).click();
	await expect(page.getByRole('alert')).toHaveText(messages['errors.validationFailed']);
	await expect(page.getByText(messages['companion.form.error.whatsapp'])).toBeVisible();
	expect(auth.calls.some((call) => call.method === 'PATCH')).toBe(false);
});

test("another companion's vendor is not found", { tag: '@ec-19' }, async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.route('**/api/v1/companion/vendors/*', (route) =>
		route.fulfill(problem(404, 'NOT_FOUND'))
	);
	await page.goto('/pendamping/01936b2e-0000-7000-8000-000000000000');
	await expect(
		page.getByRole('heading', { level: 1, name: messages['companion.detail.notFound'] })
	).toBeVisible();
});
