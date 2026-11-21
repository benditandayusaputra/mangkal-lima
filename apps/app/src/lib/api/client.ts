import createClient, { type Middleware } from 'openapi-fetch';
import { withCsrfHeader } from './csrf';
import { toApiError } from './errors';
import type { paths } from './schema';

const csrfMiddleware: Middleware = {
	onRequest({ request }) {
		return withCsrfHeader(request, document.cookie);
	}
};

const problemMiddleware: Middleware = {
	async onResponse({ response }) {
		if (response.ok) return response;
		throw await toApiError(response);
	}
};

export const api = createClient<paths>({ credentials: 'same-origin' });
api.use(csrfMiddleware, problemMiddleware);
