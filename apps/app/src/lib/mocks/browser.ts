import { http, HttpResponse, type HttpHandler } from 'msw';
import { setupWorker } from 'msw/browser';
import { toMockRoute, type MockRoute } from './routes';

const NO_CONTENT = 204;

const examples = import.meta.glob<unknown>('../../../../../docs/api/examples/*.json', {
	eager: true,
	import: 'default'
});

function respond(route: MockRoute): HttpResponse<string> {
	if (route.status === NO_CONTENT) return new HttpResponse(null, { status: route.status });
	return new HttpResponse(JSON.stringify(route.body), {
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
	await setupWorker(...handlers).start({ onUnhandledFrame: 'bypass' });
}
