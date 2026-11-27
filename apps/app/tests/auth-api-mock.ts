import type { Page, Route } from '@playwright/test';
import consumeExample from '../../../docs/api/examples/auth-link-consume.json' with { type: 'json' };
import loginExample from '../../../docs/api/examples/auth-login.json' with { type: 'json' };
import metaExample from '../../../docs/api/examples/map-meta.json' with { type: 'json' };
import { problem, readExamples, routeExamples, type ApiCall } from './vendor-api-mock';

export interface MockUser {
	readonly id: string;
	readonly role: 'VENDOR' | 'COMPANION' | 'ADMIN' | 'SUPERADMIN';
	readonly displayName: string;
	readonly hasPasskey: boolean;
	readonly passkeyRequired: boolean;
	readonly vendorId?: string;
}

export interface AuthMock {
	user: MockUser | undefined;
	readonly calls: ApiCall[];
}

export const COMPANION = loginExample.body as MockUser;
export const VENDOR = consumeExample.body as MockUser;
export const ADMIN: MockUser = {
	...COMPANION,
	role: 'ADMIN',
	displayName: 'Admin Tebet',
	hasPasskey: true
};
export const SUPERADMIN: MockUser = { ...ADMIN, role: 'SUPERADMIN', displayName: 'Superadmin' };
export const WRONG_PASSWORD = 'bukan-sandi-sari';
export const LINK_TOKEN = 'q3W9xT2mVb7LpR4sKd8NfYh1Zc6Ja0Ue5Gi-Oo_PwEr';
export const EXPIRED_TOKEN = `expired${'x'.repeat(36)}`;
export const DARTO_ID = '01936b2e-8c1f-7a3e-9d10-3f2b5c7a9f11';

const base64url = (text: string) => Buffer.from(text).toString('base64url');

const CREATION_OPTIONS = {
	rp: { name: 'Mangkal', id: 'localhost' },
	user: { id: base64url('pak-darto'), name: 'pak-darto', displayName: 'Pak Darto' },
	challenge: base64url('tantangan-daftar-passkey'),
	pubKeyCredParams: [{ type: 'public-key', alg: -7 }],
	timeout: 60000,
	excludeCredentials: [],
	authenticatorSelection: { residentKey: 'required', userVerification: 'required' },
	attestation: 'none'
};

const REQUEST_OPTIONS = {
	challenge: base64url('tantangan-masuk-passkey'),
	timeout: 60000,
	rpId: 'localhost',
	allowCredentials: [],
	userVerification: 'required'
};

function field(route: Route, name: string): unknown {
	return (route.request().postDataJSON() as Record<string, unknown>)[name];
}

async function routeSession(page: Page, session: AuthMock): Promise<void> {
	await page.route('**/api/v1/auth/me', (route) =>
		session.user
			? route.fulfill({ json: session.user })
			: route.fulfill(problem(401, 'UNAUTHENTICATED'))
	);
	await page.route('**/api/v1/auth/login', (route) => {
		if (field(route, 'password') === WRONG_PASSWORD)
			return route.fulfill(problem(401, 'UNAUTHENTICATED'));
		session.user = COMPANION;
		return route.fulfill({ json: COMPANION });
	});
	await page.route('**/api/v1/auth/register', (route) => {
		session.user = { ...COMPANION, displayName: String(field(route, 'displayName')) };
		return route.fulfill({ status: 201, json: session.user });
	});
	await page.route('**/api/v1/auth/demo', (route) =>
		route.fulfill({ json: { accounts: ['VENDOR', 'COMPANION', 'ADMIN'] } })
	);
	await page.route('**/api/v1/auth/demo/*', (route) => {
		const account = new URL(route.request().url()).pathname.split('/').pop();
		session.user = account === 'VENDOR' ? VENDOR : account === 'ADMIN' ? ADMIN : COMPANION;
		return route.fulfill({ json: session.user });
	});
	await page.route('**/api/v1/auth/link/consume', (route) => {
		if (field(route, 'token') === EXPIRED_TOKEN) return route.fulfill(problem(410, 'LINK_EXPIRED'));
		session.user = VENDOR;
		return route.fulfill({ json: VENDOR });
	});
	await page.route('**/api/v1/auth/logout', (route) => {
		session.user = undefined;
		return route.fulfill({ status: 204 });
	});
}

async function routeWebAuthn(page: Page, session: AuthMock): Promise<void> {
	await page.route('**/webauthn/register/options', (route) =>
		route.fulfill({ json: CREATION_OPTIONS })
	);
	await page.route('**/webauthn/register', (route) => {
		session.calls.push({
			method: 'POST',
			path: '/webauthn/register',
			body: route.request().postDataJSON() as unknown
		});
		return route.fulfill({ json: { success: true } });
	});
	await page.route('**/webauthn/authenticate/options', (route) =>
		route.fulfill({ json: REQUEST_OPTIONS })
	);
	await page.route('**/login/webauthn', (route) => {
		session.user = { ...VENDOR, hasPasskey: true };
		return route.fulfill({ json: { authenticated: true, redirectUrl: '/' } });
	});
}

export async function mockAuthApi(page: Page, initial?: MockUser): Promise<AuthMock> {
	const session: AuthMock = { user: initial, calls: [] };
	await page.route('**/api/v1/map/meta', (route) => route.fulfill({ json: metaExample.body }));
	await page.route('https://tiles.openfreemap.org/**', (route) => route.abort());
	const examples = ['companion-', 'auth-passkey', 'admin-'].flatMap(readExamples);
	await routeExamples(page, examples, session.calls);
	await routeSession(page, session);
	await routeWebAuthn(page, session);
	return session;
}

export async function addPlatformAuthenticator(page: Page): Promise<void> {
	const cdp = await page.context().newCDPSession(page);
	await cdp.send('WebAuthn.enable');
	await cdp.send('WebAuthn.addVirtualAuthenticator', {
		options: {
			protocol: 'ctap2',
			transport: 'internal',
			hasResidentKey: true,
			hasUserVerification: true,
			isUserVerified: true,
			automaticPresenceSimulation: true
		}
	});
}
