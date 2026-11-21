const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS']);
const CSRF_COOKIE = 'XSRF-TOKEN';
const CSRF_HEADER = 'X-XSRF-TOKEN';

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
