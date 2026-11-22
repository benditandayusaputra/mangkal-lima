import { http, HttpResponse, type HttpHandler } from 'msw';
import type { SimClockTarget, SimInput, SimPersona } from '#lib/features/coba/sim-api.ts';
import { createSimMock } from './sim-engine';

const OK = 200;
const CREATED = 201;
const UNAUTHORIZED = 401;
const TOKEN_HEADER = 'X-Sim-Token';

type Shift = (body: unknown) => unknown;

function json(body: unknown, shift: Shift, status = OK): HttpResponse<string> {
	return new HttpResponse(JSON.stringify(shift(body)), {
		status,
		headers: { 'Content-Type': 'application/json' }
	});
}

function unauthenticated(): HttpResponse<string> {
	return new HttpResponse(JSON.stringify({ status: UNAUTHORIZED, code: 'UNAUTHENTICATED' }), {
		status: UNAUTHORIZED,
		headers: { 'Content-Type': 'application/problem+json' }
	});
}

function reply(body: unknown, shift: Shift): HttpResponse<string> {
	return body === undefined ? unauthenticated() : json(body, shift);
}

export function simHandlers(shift: Shift): HttpHandler[] {
	const sim = createSimMock();
	const token = (request: Request) => request.headers.get(TOKEN_HEADER) ?? '';
	return [
		http.post('/api/v1/sim/sessions', async ({ request }) => {
			const { persona } = (await request.json()) as { persona: SimPersona };
			return json(sim.create(persona), shift, CREATED);
		}),
		http.post('/api/v1/sim/sessions/:id/inputs', async ({ request, params }) => {
			const input = (await request.json()) as SimInput;
			return reply(sim.input(String(params.id), token(request), input), shift);
		}),
		http.post('/api/v1/sim/sessions/:id/clock', async ({ request, params }) => {
			const { target } = (await request.json()) as { target: SimClockTarget };
			return reply(sim.advance(String(params.id), token(request), target), shift);
		}),
		http.post('/api/v1/sim/sessions/:id/web-login', ({ request, params }) =>
			reply(sim.login(String(params.id), token(request)), shift)
		),
		http.get('/api/v1/me/plan', () => {
			const plan = sim.currentPlan();
			return plan === undefined ? undefined : json(plan, shift);
		})
	];
}
