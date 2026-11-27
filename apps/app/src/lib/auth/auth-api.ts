import { api } from '#lib/api/client.ts';
import type { components } from '../api/schema';

type Schemas = components['schemas'];

export type SessionUser = Schemas['SessionUser'];
export type Role = Schemas['Role'];
export type Passkey = Schemas['PasskeyView'];
export type LoginRequest = Schemas['LoginRequest'];
export type RegisterRequest = Schemas['RegisterRequest'];
export type DemoAccount = Schemas['DemoAccount'];

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

export async function fetchMe(): Promise<SessionUser> {
	return present((await api.GET('/api/v1/auth/me')).data);
}

export async function login(body: LoginRequest): Promise<SessionUser> {
	return present((await api.POST('/api/v1/auth/login', { body })).data);
}

export async function register(body: RegisterRequest): Promise<SessionUser> {
	return present((await api.POST('/api/v1/auth/register', { body })).data);
}

export async function consumeLink(token: string): Promise<SessionUser> {
	return present((await api.POST('/api/v1/auth/link/consume', { body: { token } })).data);
}

export async function fetchDemoAccounts(): Promise<DemoAccount[]> {
	return present((await api.GET('/api/v1/auth/demo')).data).accounts;
}

export async function signInAsDemo(account: DemoAccount): Promise<SessionUser> {
	const { data } = await api.POST('/api/v1/auth/demo/{account}', {
		params: { path: { account } }
	});
	return present(data);
}

export async function logout(): Promise<void> {
	await api.POST('/api/v1/auth/logout');
}

export async function listPasskeys(): Promise<Passkey[]> {
	return present((await api.GET('/api/v1/auth/passkeys')).data);
}

export async function renamePasskey(id: string, label: string): Promise<Passkey> {
	const { data } = await api.PATCH('/api/v1/auth/passkeys/{id}', {
		params: { path: { id } },
		body: { label }
	});
	return present(data);
}

export async function deletePasskey(id: string): Promise<void> {
	await api.DELETE('/api/v1/auth/passkeys/{id}', { params: { path: { id } } });
}
