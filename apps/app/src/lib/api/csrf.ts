const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS']);
const CSRF_COOKIE = 'XSRF-TOKEN';
const CSRF_HEADER = 'X-XSRF-TOKEN';
const CSRF_SOURCE = '/api/v1/auth/me';

let pendingCookie: Promise<unknown> | undefined;

export function readCookie(cookies: string, name: string): string | undefined {
	const prefix = `${name}=`;
	const entry = cookies.split(/;\s*/).find((part) => part.startsWith(prefix));
	return entry === undefined ? undefined : decodeURIComponent(entry.slice(prefix.length));
}

export function withCsrfHeader(request: Request, cookies: string): Request {
	if (SAFE_METHODS.has(request.method)) return request;
	const token = readCookie(cookies, CSRF_COOKIE);
	if (token !== undefined) request.headers.set(CSRF_HEADER, token);
	return request;
}

export function needsCsrfCookie(method: string, cookies: string): boolean {
	return !SAFE_METHODS.has(method) && readCookie(cookies, CSRF_COOKIE) === undefined;
}

async function fetchCsrfCookie(): Promise<void> {
	pendingCookie ??= fetch(CSRF_SOURCE, { credentials: 'same-origin' })
		.catch(() => undefined)
		.finally(() => {
			pendingCookie = undefined;
		});
	await pendingCookie;
}

export async function withFreshCsrfHeader(request: Request): Promise<Request> {
	if (needsCsrfCookie(request.method, document.cookie)) await fetchCsrfCookie();
	return withCsrfHeader(request, document.cookie);
}
