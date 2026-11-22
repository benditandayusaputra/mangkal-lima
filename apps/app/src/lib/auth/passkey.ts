import {
	browserSupportsWebAuthn,
	platformAuthenticatorIsAvailable,
	startAuthentication,
	startRegistration,
	type PublicKeyCredentialCreationOptionsJSON,
	type PublicKeyCredentialRequestOptionsJSON
} from '@simplewebauthn/browser';
import { withCsrfHeader } from '#lib/api/csrf.ts';
import { toApiError } from '#lib/api/errors.ts';
import { t } from '#lib/i18n/messages.ts';
import { fetchMe, type SessionUser } from './auth-api';

const REGISTER_OPTIONS = '/webauthn/register/options';
const REGISTER = '/webauthn/register';
const AUTHENTICATE_OPTIONS = '/webauthn/authenticate/options';
const AUTHENTICATE = '/login/webauthn';
const LABEL_MAX_LENGTH = 40;

const DEVICES: readonly (readonly [RegExp, string])[] = [
	[/iPhone/, 'iPhone'],
	[/iPad/, 'iPad'],
	[/Android/, 'HP Android'],
	[/Windows/, 'Windows'],
	[/Mac OS X|Macintosh/, 'Mac'],
	[/Linux/, 'Linux']
];

export async function passkeySupported(): Promise<boolean> {
	if (!browserSupportsWebAuthn()) return false;
	try {
		return await platformAuthenticatorIsAvailable();
	} catch {
		return false;
	}
}

export function deviceLabel(userAgent: string): string {
	const found = DEVICES.find(([pattern]) => pattern.test(userAgent));
	return (found?.[1] ?? t('passkey.device')).slice(0, LABEL_MAX_LENGTH);
}

async function postJson<T>(path: string, body?: unknown): Promise<T> {
	const request = new Request(path, {
		method: 'POST',
		credentials: 'same-origin',
		headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
		body: body === undefined ? undefined : JSON.stringify(body)
	});
	const response = await fetch(withCsrfHeader(request, document.cookie));
	if (!response.ok) throw await toApiError(response);
	return (await response.json()) as T;
}

export async function registerPasskey(label: string): Promise<void> {
	const optionsJSON = await postJson<PublicKeyCredentialCreationOptionsJSON>(REGISTER_OPTIONS);
	const credential = await startRegistration({ optionsJSON });
	await postJson(REGISTER, { publicKey: { credential, label } });
}

export async function signInWithPasskey(): Promise<SessionUser> {
	const optionsJSON = await postJson<PublicKeyCredentialRequestOptionsJSON>(AUTHENTICATE_OPTIONS);
	const credential = await startAuthentication({ optionsJSON });
	await postJson(AUTHENTICATE, credential);
	return fetchMe();
}
