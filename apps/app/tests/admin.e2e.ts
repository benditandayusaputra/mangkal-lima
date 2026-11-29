import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';
import messages from '../src/lib/i18n/id.json' with { type: 'json' };
import { ADMIN, COMPANION, SUPERADMIN, mockAuthApi } from './auth-api-mock';
import { problem } from './vendor-api-mock';

const BLOCKING_IMPACTS = new Set(['serious', 'critical']);
const ADMIN_ROUTES = [
	'/admin',
	'/admin/titik',
	'/admin/acara',
	'/admin/laporan',
	'/admin/evaluasi',
	'/admin/analisis'
];

async function expectNoBlockingViolations(page: Page): Promise<void> {
	await expect(page).toHaveTitle(/Mangkal/);
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
	const { violations } = await new AxeBuilder({ page }).analyze();
	expect(violations.filter((v) => BLOCKING_IMPACTS.has(v.impact ?? ''))).toEqual([]);
}

for (const path of ADMIN_ROUTES) {
	test(`${path} has no serious or critical axe violations`, async ({ page }) => {
		await mockAuthApi(page, ADMIN);
		await page.goto(path);
		await expect(page.getByText(messages['admin.loading'])).toHaveCount(0);
		await expectNoBlockingViolations(page);
	});
}

test('/admin/analisis in the dark theme has no serious or critical axe violations', async ({
	page
}) => {
	await page.addInitScript(() => {
		localStorage.setItem('mangkal-theme', 'dark');
	});
	await mockAuthApi(page, ADMIN);
	await page.goto('/admin/analisis');
	await expect(page.getByRole('heading', { name: 'Lokbin Tebet Timur, 11.00' })).toBeVisible();
	await expectNoBlockingViolations(page);
});

test('the summary shows metrics and job status', { tag: '@smoke' }, async ({ page }) => {
	await mockAuthApi(page, ADMIN);
	await page.goto('/admin');
	await expect(
		page.getByText(messages['admin.metrics.activeVendors'], { exact: true })
	).toBeVisible();
	await expect(
		page.getByRole('rowheader', { name: messages['admin.jobs.name.DAILY_PLAN'] })
	).toBeVisible();
	await page.getByRole('button', { name: messages['admin.replan.submit'] }).click();
	await expect(
		page.getByText(messages['admin.replan.done'].replace('{{count}}', '18'))
	).toBeVisible();
});

test('companions cannot open the admin area', async ({ page }) => {
	await mockAuthApi(page, COMPANION);
	await page.goto('/admin');
	await page.waitForURL('**/pendamping');
});

test('deleting an event says so, and a failed delete is reported', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/acara');
	await page.getByRole('button', { name: messages['admin.action.delete'] }).first().click();
	await page.getByRole('button', { name: messages['admin.action.yesDelete'] }).click();
	await expect(page.getByText(messages['admin.action.deleted'])).toBeVisible();
	expect(
		auth.calls.some((call) => call.method === 'DELETE' && call.path.includes('/events/'))
	).toBe(true);

	await page.route('**/api/v1/admin/events/*', (route) =>
		route.request().method() === 'DELETE'
			? route.fulfill(problem(500, 'UNEXPECTED'))
			: route.fallback()
	);
	await page.getByRole('button', { name: messages['admin.action.delete'] }).first().click();
	await page.getByRole('button', { name: messages['admin.action.yesDelete'] }).click();
	await expect(page.getByRole('alert')).toHaveText(messages['errors.generic']);
	await expect(page.getByText(messages['admin.action.deleted'])).toHaveCount(0);
});

test('a new event is saved with Jakarta times', { tag: '@smoke' }, async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/acara');
	await page.getByRole('button', { name: messages['admin.events.add'] }).click();
	await page.getByLabel(messages['admin.events.name']).fill('Bazar RW 05');
	await page.getByLabel(messages['admin.form.lat']).fill('-6.2289');
	await page.getByLabel(messages['admin.form.lng']).fill('106.851');
	await page.getByLabel(messages['admin.events.startsAt']).fill('2026-11-28T16:00');
	await page.getByLabel(messages['admin.events.endsAt']).fill('2026-11-28T15:00');
	await page.getByRole('button', { name: messages['admin.action.save'] }).click();
	await expect(page.getByRole('alert')).toHaveText(messages['admin.form.error.time']);

	await page.getByLabel(messages['admin.events.endsAt']).fill('2026-11-28T21:00');
	await page.getByRole('button', { name: messages['admin.action.save'] }).click();
	await expect(page.getByText(messages['admin.events.saved'])).toBeVisible();
	const sent = auth.calls.find((call) => call.method === 'POST' && call.path.endsWith('/events'));
	expect(sent?.body).toMatchObject({
		name: 'Bazar RW 05',
		center: { lat: -6.2289, lng: 106.851 },
		startsAt: '2026-11-28T16:00:00+07:00',
		endsAt: '2026-11-28T21:00:00+07:00'
	});
});

test('a short Google Maps link fills the location through the API', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/acara');
	await page.getByRole('button', { name: messages['admin.events.add'] }).click();
	await page.getByLabel(messages['admin.form.mapsLink']).fill('https://maps.app.goo.gl/AbCdEf');
	await expect(page.getByText(messages['admin.form.mapsLinkRead'])).toBeVisible();
	await expect(page.getByLabel(messages['admin.form.lat'])).toHaveValue('-6.2297');
	expect(auth.calls.find((call) => call.path.endsWith('/maps-links/resolve'))?.body).toEqual({
		url: 'https://maps.app.goo.gl/AbCdEf'
	});
});

test('stop points can be edited and deleted', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/titik');
	await page
		.getByRole('button', { name: `${messages['admin.action.edit']} Lokbin Tebet Timur` })
		.click();
	await page.getByLabel(messages['admin.points.label']).fill('Lokbin Tebet Timur sisi utara');
	await page.getByRole('button', { name: messages['admin.action.save'] }).click();
	await expect(page.getByText(messages['admin.action.saved'])).toBeVisible();
	expect(auth.calls.some((call) => call.method === 'PUT')).toBe(true);

	await page.getByRole('button', { name: 'Hapus depan SD Tebet Barat 01' }).click();
	await page.getByRole('button', { name: messages['admin.action.yesDelete'] }).click();
	await expect.poll(() => auth.calls.some((call) => call.method === 'DELETE')).toBe(true);
});

test('a flagged report can be approved', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/laporan');
	await page.getByRole('button', { name: messages['admin.moderation.approve'] }).first().click();
	await expect(page.getByText(messages['admin.moderation.approved'])).toBeVisible();
	expect(auth.calls.some((call) => call.path.endsWith('/approve'))).toBe(true);
});

test('interviews upload and the evaluation shows M1 and M2', async ({ page }) => {
	await mockAuthApi(page, ADMIN);
	await page.goto('/admin/evaluasi');
	await page.getByRole('button', { name: messages['admin.eval.upload'] }).click();
	await page.getByLabel(messages['admin.eval.file']).setInputFiles({
		name: 'interviews.csv',
		mimeType: 'text/csv',
		buffer: Buffer.from('interviewed_on,respondent_code\n2026-11-22,R01\n')
	});
	await page
		.getByRole('button', { name: messages['admin.eval.uploadSubmit'], exact: true })
		.click();
	await expect(
		page.getByText(messages['admin.eval.imported'].replace('{{count}}', '46'))
	).toBeVisible();
	await page.getByRole('button', { name: messages['admin.eval.run'] }).click();
	await expect(page.getByRole('rowheader', { name: 'M1 hit rate 3 teratas' })).toBeVisible();
});

test('missed stops get a follow-up and the week can be snapshotted', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin/analisis');
	const missed = page.getByRole('listitem').filter({ hasText: 'Lokbin Tebet Timur, 11.00' });
	await missed
		.getByRole('button', { name: messages['admin.analysis.action.TURUNKAN_PRIORITAS'] })
		.click();
	await expect(missed.getByText(messages['admin.analysis.actionDone'])).toBeVisible();
	expect(
		auth.calls.find((call) => call.method === 'POST' && call.path.endsWith('/analysis/actions'))
			?.body
	).toMatchObject({ action: 'TURUNKAN_PRIORITAS' });

	await page.getByRole('button', { name: messages['admin.analysis.snapshot'] }).click();
	await expect(page.getByText(messages['admin.analysis.snapshotDone'])).toBeVisible();
	await expect(page.getByRole('link', { name: /Download CSV/ }).first()).toHaveAttribute(
		'href',
		/\/api\/v1\/admin\/analysis\/reports\/.+\.csv$/
	);
});

test('/admin/akun has no serious or critical axe violations', async ({ page }) => {
	await mockAuthApi(page, SUPERADMIN);
	await page.goto('/admin/akun');
	await expect(page.getByRole('rowheader', { name: /Sari Admin/ })).toBeVisible();
	await expectNoBlockingViolations(page);
});

test('a superadmin creates an admin account', { tag: '@smoke' }, async ({ page }) => {
	const auth = await mockAuthApi(page, SUPERADMIN);
	await page.goto('/admin');
	await page.getByRole('link', { name: messages['admin.nav.users'] }).click();
	await page.getByRole('button', { name: messages['admin.users.add'] }).click();
	await page.getByLabel(messages['admin.users.name']).fill('Budi Admin');
	await page.getByLabel(messages['admin.users.email']).fill('Budi@Mangkal.id');
	await page.getByLabel(messages['admin.users.password']).fill('pendek');
	await page.getByRole('button', { name: messages['admin.action.save'] }).click();
	await expect(page.getByRole('alert')).toHaveText(messages['admin.users.error.password']);

	await page.getByLabel(messages['admin.users.password']).fill('sandi-awal-budi-2026');
	await page.getByRole('button', { name: messages['admin.action.save'] }).click();
	await expect(page.getByText(messages['admin.users.created'])).toBeVisible();
	const sent = auth.calls.find((call) => call.method === 'POST' && call.path.endsWith('/users'));
	expect(sent?.body).toEqual({
		displayName: 'Budi Admin',
		email: 'budi@mangkal.id',
		password: 'sandi-awal-budi-2026',
		role: 'ADMIN'
	});

	await page.getByRole('button', { name: `${messages['admin.users.disable']} Sari Admin` }).click();
	await expect(page.getByText(messages['admin.users.disabledDone'])).toBeVisible();
	expect(auth.calls.find((call) => call.method === 'PATCH')?.body).toEqual({ disabled: true });
});

test('admins without the superadmin role do not see account management', async ({ page }) => {
	await mockAuthApi(page, ADMIN);
	await page.goto('/admin');
	await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
	await expect(page.getByRole('link', { name: messages['admin.nav.users'] })).toHaveCount(0);
	await page.goto('/admin/akun');
	await page.waitForURL(/\/admin$/);
});

test('an admin starts the base score job by hand', async ({ page }) => {
	const auth = await mockAuthApi(page, ADMIN);
	await page.goto('/admin');
	const job = messages['admin.jobs.run.BASE_SCORES'];
	await page.getByRole('button', { name: `${messages['admin.jobs.start']} ${job}` }).click();
	await expect(
		page.getByText(messages['admin.jobs.started'].replace('{{job}}', job))
	).toBeVisible();
	expect(auth.calls.some((call) => call.path.endsWith('/admin/jobs/BASE_SCORES'))).toBe(true);
});

for (const path of ['/tentang-data', '/privasi']) {
	test(`${path} has no serious or critical axe violations`, async ({ page }) => {
		await page.emulateMedia({ reducedMotion: 'reduce' });
		await page.goto(path);
		await expectNoBlockingViolations(page);
	});
}

test('/tentang-data credits every data source', async ({ page }) => {
	await page.goto('/tentang-data');
	await expect(page.getByText(messages['aboutData.sources.osm.license'])).toBeVisible();
	await expect(page.getByText(messages['aboutData.sources.weather.license'])).toBeVisible();
});
