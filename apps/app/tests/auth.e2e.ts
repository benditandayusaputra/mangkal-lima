import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import {
	COMPANION,
	EXPIRED_TOKEN,
	LINK_TOKEN,
	VENDOR,
	WRONG_PASSWORD,
	addPlatformAuthenticator,
	mockAuthApi
} from './auth-api-mock';
import { mockVendorApi } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);

async function expectNoBlockingViolations(page: Page): Promise<void> {
	await expect(page).toHaveTitle(/Mangkal/);
	const { violations } = await new AxeBuilder({ page }).exclude('.maplibregl-canvas').analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
}

async function signInWithEmail(page: Page, password: string): Promise<void> {
	await page.goto('/masuk');
	await page.getByText(messages['auth.password.toggle']).click();
	await page.getByLabel(messages['auth.email']).fill('sari@example.org');
	await page.getByLabel(messages['auth.password']).fill(password);
	await page.getByRole('button', { name: messages['auth.submit'], exact: true }).click();
}

test('a demo account signs in with one click', { tag: '@smoke' }, async ({ page }) => {
	await mockAuthApi(page);
	await page.goto('/masuk');
	await expect(page.getByRole('heading', { name: messages['auth.demo.title'] })).toBeVisible();
	await expectNoBlockingViolations(page);
	await page.getByRole('button', { name: new RegExp(messages['auth.demo.COMPANION']) }).click();
	await page.waitForURL('**/pendamping');
	await expect(
		page.getByRole('heading', { level: 1, name: messages['companion.home.title'] })
	).toBeVisible();
});

test('the demo section stays hidden when demo login is off', async ({ page }) => {
	await mockAuthApi(page);
	await page.route('**/api/v1/auth/demo', (route) => route.fulfill({ json: { accounts: [] } }));
	await page.goto('/masuk');
	await expect(page.getByText(messages['auth.password.toggle'])).toBeVisible();
	await expect(page.getByText(messages['auth.demo.title'])).toHaveCount(0);
});

test('a used link on a phone that is already signed in opens the plan', async ({ page }) => {
	await mockAuthApi(page, VENDOR);
	await mockVendorApi(page);
	await page.goto(`/m/${EXPIRED_TOKEN}`);
	await page.waitForURL('**/p');
});

test(
	'a companion signs in with email and sees their vendors',
	{ tag: '@smoke' },
	async ({ page }) => {
		await mockAuthApi(page);
		await signInWithEmail(page, 'rahasia-sari-123');
		await page.waitForURL('**/pendamping');
		await expect(
			page.getByRole('heading', { level: 1, name: messages['companion.home.title'] })
		).toBeVisible();
		await expect(page.getByRole('link', { name: /Pak Darto/ })).toBeVisible();
	}
);

test('a wrong password gets the same message for any account', async ({ page }) => {
	await mockAuthApi(page);
	await signInWithEmail(page, WRONG_PASSWORD);
	await expect(page.getByRole('alert')).toHaveText(messages['auth.signIn.failed']);
});

test('/masuk has no serious or critical axe violations in both themes', async ({ page }) => {
	await mockAuthApi(page);
	await page.goto('/masuk');
	await page.getByText(messages['auth.password.toggle']).click();
	await expectNoBlockingViolations(page);
	await page.evaluate(() => {
		document.documentElement.setAttribute('data-theme', 'dark');
	});
	await expectNoBlockingViolations(page);
});

test(
	'without a screen lock the fingerprint button is hidden',
	{ tag: '@ec-31' },
	async ({ page }) => {
		await page.addInitScript(() => {
			PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable = () =>
				Promise.resolve(false);
		});
		await mockAuthApi(page);
		await page.goto('/masuk');
		await expect(page.getByText(messages['passkey.unsupported'])).toBeVisible();
		await expect(page.getByRole('button', { name: messages['passkey.signIn'] })).toHaveCount(0);
	}
);

test(
	'a WhatsApp link opens /p and the fingerprint works next time',
	{ tag: ['@smoke', '@ec-36'] },
	async ({ page }) => {
		await mockVendorApi(page);
		const auth = await mockAuthApi(page);
		await addPlatformAuthenticator(page);

		await page.goto(`/m/${LINK_TOKEN}`);
		await expect(page.getByText(messages['link.offer'])).toBeVisible();
		await expectNoBlockingViolations(page);
		await page.getByRole('button', { name: messages['passkey.use'] }).click();
		await expect(page.getByText(messages['passkey.created'])).toBeVisible();
		expect(auth.calls.some((call) => call.path === '/webauthn/register')).toBe(true);

		await page.getByRole('button', { name: messages['link.openPlan'] }).click();
		await page.waitForURL('**/p');
		await page.goto('/p/atur');
		await page.getByRole('button', { name: messages['vendor.settings.signOut'] }).click();
		await page.waitForURL('**/masuk');

		await page.getByRole('button', { name: messages['passkey.signIn'] }).click();
		await page.waitForURL('**/p');
		expect(auth.user?.role).toBe(VENDOR.role);
	}
);

test('a used or old link asks for a new one', { tag: '@ec-18' }, async ({ page }) => {
	await mockAuthApi(page);
	await page.goto(`/m/${EXPIRED_TOKEN}`);
	await expect(page.getByRole('heading', { name: messages['link.expired.title'] })).toBeVisible();
	await expect(page.getByRole('link', { name: messages['link.otherWay'] })).toBeVisible();
	await expectNoBlockingViolations(page);
});

test('/daftar registers a companion', async ({ page }) => {
	await mockAuthApi(page);
	await page.goto('/daftar');
	await expectNoBlockingViolations(page);
	await page.getByLabel(messages['auth.name']).fill('Sari');
	await page.getByLabel(messages['auth.email']).fill('sari@example.org');
	await page.getByLabel(messages['auth.password']).fill('rahasia-sari-123');
	await page.getByRole('button', { name: messages['auth.register.submit'], exact: true }).click();
	await page.waitForURL('**/pendamping');
	await expect(page.getByText('Halo, Sari')).toBeVisible();
});

test('signed out visitors are sent to /masuk', async ({ page }) => {
	await mockAuthApi(page);
	await page.goto('/pendamping');
	await page.waitForURL('**/masuk');
	await expect(
		page.getByRole('heading', { level: 1, name: messages['auth.signIn.title'] })
	).toBeVisible();
});

test('signed in visitors skip the login and register pages', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.goto('/masuk');
	await page.waitForURL('**/pendamping');
	await page.goto('/daftar');
	await page.waitForURL('**/pendamping');
});

test('a vendor who leaves Mangkal confirms it and lands on login', async ({ page }) => {
	await mockVendorApi(page);
	await mockAuthApi(page, VENDOR);
	await page.goto('/p/atur');
	await page.getByRole('button', { name: messages['vendor.settings.leave'] }).click();
	const yes = page.getByRole('button', { name: messages['vendor.settings.leaveYes'] });
	await expect(yes).toBeDisabled();
	await page.getByLabel(messages['vendor.settings.leaveAcknowledge']).check();
	await yes.click();
	await page.waitForURL('**/masuk');
	await expect(
		page.getByRole('heading', { name: messages['vendor.settings.leaveDone'] })
	).toBeVisible();
});

test('a vendor opening a companion page lands on /p', async ({ page }) => {
	await mockVendorApi(page);
	await mockAuthApi(page, VENDOR);
	await page.goto('/pendamping');
	await page.waitForURL('**/p');
});

test('/akun lists passkeys, renames one and signs out', async ({ page }) => {
	const auth = await mockAuthApi(page, COMPANION);
	await page.goto('/akun');
	await expect(page.getByText('HP Android')).toBeVisible();
	await expectNoBlockingViolations(page);

	await page.getByRole('button', { name: messages['account.passkeys.rename'] }).click();
	await page.getByLabel(messages['account.passkeys.label']).fill('HP kerja');
	await page.getByRole('button', { name: messages['account.passkeys.save'] }).click();
	await expect(page.getByText('HP kerja')).toBeVisible();

	await page.getByRole('button', { name: messages['account.signOut'] }).click();
	await page.waitForURL('**/masuk');
	expect(auth.user).toBeUndefined();
});
