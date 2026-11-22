import { http, HttpResponse, type HttpHandler } from 'msw';
import { setupWorker } from 'msw/browser';
import { EXAMPLE_ANCHOR_DATE, shiftDates, toMockRoute, type MockRoute } from './routes';
import { authHandlers } from './auth-handlers';
import { simHandlers } from './sim-handlers';

const NO_CONTENT = 204;
const today = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Jakarta' }).format(new Date());

const examples = import.meta.glob<unknown>('../../../../../docs/api/examples/*.json', {
	eager: true,
	import: 'default'
});

function respond(route: MockRoute): HttpResponse<string> {
	if (route.status === NO_CONTENT) return new HttpResponse(null, { status: route.status });
	return new HttpResponse(JSON.stringify(shiftDates(route.body, EXAMPLE_ANCHOR_DATE, today)), {
		status: route.status,
		headers: { 'Content-Type': 'application/json' }
	});
}

function toHandler(route: MockRoute): HttpHandler {
	return http[route.method](route.path, () => respond(route));
}

export async function startMocking(): Promise<void> {
	const handlers = Object.entries(examples).map(([source, example]) =>
		toHandler(toMockRoute(source, example))
	);
	const shift = (body: unknown) => shiftDates(body, EXAMPLE_ANCHOR_DATE, today);
	await setupWorker(...authHandlers(), ...simHandlers(shift), ...handlers).start({
		onUnhandledFrame: 'bypass'
	});
}
