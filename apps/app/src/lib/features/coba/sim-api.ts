import { api } from '#lib/api/client.ts';
import type { components } from '../../api/schema';

type Schemas = components['schemas'];

export type SimPersona = Schemas['SimPersona'];
export type SimSessionView = Schemas['SimSessionView'];
export type SimTurn = Schemas['SimTurn'];
export type SimClockTarget = Schemas['SimClockTarget'];
export type SimInput = Schemas['SimInputRequest'];
export type ChatMessage = Schemas['ChatMessage'];
export type ChatButton = Schemas['ChatButton'];
export type GeoPoint = Schemas['GeoPoint'];

export interface SimCredentials {
	readonly id: string;
	readonly token: string;
}

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

function scope({ id, token }: SimCredentials) {
	return { path: { id }, header: { 'X-Sim-Token': token } };
}

export async function createSimSession(persona: SimPersona): Promise<SimSessionView> {
	return present((await api.POST('/api/v1/sim/sessions', { body: { persona } })).data);
}

export async function sendSimInput(session: SimCredentials, input: SimInput): Promise<SimTurn> {
	const { data } = await api.POST('/api/v1/sim/sessions/{id}/inputs', {
		params: scope(session),
		body: input
	});
	return present(data);
}

export async function advanceSimClock(
	session: SimCredentials,
	target: SimClockTarget
): Promise<SimTurn> {
	const { data } = await api.POST('/api/v1/sim/sessions/{id}/clock', {
		params: scope(session),
		body: { target }
	});
	return present(data);
}

export async function loginAsSimVendor(session: SimCredentials): Promise<void> {
	await api.POST('/api/v1/sim/sessions/{id}/web-login', { params: scope(session) });
}
