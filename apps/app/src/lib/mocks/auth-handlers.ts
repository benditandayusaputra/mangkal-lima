import { http, HttpResponse, type HttpHandler, type JsonBodyType } from 'msw';
import consumeExample from '../../../../../docs/api/examples/auth-link-consume.json' with { type: 'json' };
import loginExample from '../../../../../docs/api/examples/auth-login.json' with { type: 'json' };
import meExample from '../../../../../docs/api/examples/auth-me.json' with { type: 'json' };
import registerExample from '../../../../../docs/api/examples/auth-register.json' with { type: 'json' };

const UNAUTHORIZED = 401;
const GONE = 410;
const NO_CONTENT = 204;
const EXPIRED_TOKEN_PREFIX = 'expired';
const ADMIN_EMAIL_PREFIX = 'admin';
const ADMIN = { ...loginExample.body, role: 'ADMIN', displayName: 'Admin Tebet', hasPasskey: true };

function problem(status: number, code: string): HttpResponse<string> {
	return new HttpResponse(JSON.stringify({ status, code }), {
		status,
		headers: { 'Content-Type': 'application/problem+json' }
	});
}

export function authHandlers(): HttpHandler[] {
	let user: JsonBodyType | undefined = meExample.body;
	const signIn = (next: JsonBodyType, status: number) => {
		user = next;
		return HttpResponse.json(next, { status });
	};
	return [
		http.get('/api/v1/auth/me', () =>
			user === undefined ? problem(UNAUTHORIZED, 'UNAUTHENTICATED') : HttpResponse.json(user)
		),
		http.post('/api/v1/auth/login', async ({ request }) => {
			const { email } = (await request.json()) as { email: string };
			const user = email.startsWith(ADMIN_EMAIL_PREFIX) ? ADMIN : loginExample.body;
			return signIn(user, loginExample.status);
		}),
		http.post('/api/v1/auth/register', async ({ request }) => {
			const { displayName } = (await request.json()) as { displayName: string };
			return signIn({ ...registerExample.body, displayName }, registerExample.status);
		}),
		http.post('/api/v1/auth/link/consume', async ({ request }) => {
			const { token } = (await request.json()) as { token: string };
			if (token.startsWith(EXPIRED_TOKEN_PREFIX)) return problem(GONE, 'LINK_EXPIRED');
			return signIn(consumeExample.body, consumeExample.status);
		}),
		http.post('/api/v1/auth/logout', () => {
			user = undefined;
			return new HttpResponse(null, { status: NO_CONTENT });
		})
	];
}
