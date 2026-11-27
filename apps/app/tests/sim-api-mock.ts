import type { Page, Route } from '@playwright/test';
import metaExample from '../../../docs/api/examples/map-meta.json' with { type: 'json' };
import type { SimClockTarget, SimInput, SimPersona } from '../src/lib/features/coba/sim-api';
import { createSimMock, type SimMock } from '../src/lib/mocks/sim-engine';

const SESSION_ACTION = /\/api\/v1\/sim\/sessions\/([^/]+)\/(inputs|clock|web-login)$/;

function problem(status: number, code: string) {
	return {
		status,
		contentType: 'application/problem+json',
		body: JSON.stringify({ status, code })
	};
}

function act(sim: SimMock, route: Route): unknown {
	const request = route.request();
	const [, id = '', action = ''] = SESSION_ACTION.exec(new URL(request.url()).pathname) ?? [];
	const token = request.headers()['x-sim-token'] ?? '';
	if (action === 'inputs') return sim.input(id, token, request.postDataJSON() as SimInput);
	if (action === 'clock') {
		const { target } = request.postDataJSON() as { target: SimClockTarget };
		return sim.advance(id, token, target);
	}
	return sim.login(id, token);
}

export async function mockSimApi(
	page: Page,
	options: { limited?: boolean } = {}
): Promise<SimMock> {
	const sim = createSimMock();
	await page.route('**/api/v1/map/meta', (route) => route.fulfill({ json: metaExample.body }));
	await page.route('https://tiles.openfreemap.org/**', (route) => route.abort());
	await page.route('**/api/v1/sim/sessions', (route) => {
		if (options.limited) return route.fulfill(problem(429, 'RATE_LIMITED'));
		const { persona } = route.request().postDataJSON() as { persona: SimPersona };
		return route.fulfill({ status: 201, json: sim.create(persona) });
	});
	await page.route(SESSION_ACTION, (route) => {
		const result = act(sim, route);
		return result === undefined
			? route.fulfill(problem(401, 'UNAUTHENTICATED'))
			: route.fulfill({ json: result });
	});
	await page.route(/\/api\/v1\/me\/plan(\?.*)?$/, (route) => {
		const plan = sim.currentPlan();
		return plan ? route.fulfill({ json: plan }) : route.fulfill(problem(404, 'NOT_FOUND'));
	});
	return sim;
}
