import { describe, expect, it } from 'vitest';
import { needsCsrfCookie, readCookie, withCsrfHeader } from './csrf';

const COOKIES = 'MANGKAL_PREF=a; XSRF-TOKEN=abc%3D123; other=1';
const REPORTS_URL = 'http://localhost/api/v1/me/reports';

describe('readCookie', () => {
	it('decodes the named cookie', () => {
		expect(readCookie(COOKIES, 'XSRF-TOKEN')).toBe('abc=123');
	});

	it('returns undefined when missing', () => {
		expect(readCookie('a=1', 'XSRF-TOKEN')).toBeUndefined();
	});
});

describe('withCsrfHeader', () => {
	it.each(['POST', 'PATCH', 'PUT', 'DELETE'])('adds the header to %s requests', (method) => {
		const request = withCsrfHeader(new Request(REPORTS_URL, { method }), COOKIES);
		expect(request.headers.get('X-XSRF-TOKEN')).toBe('abc=123');
	});

	it('leaves GET requests untouched', () => {
		const request = withCsrfHeader(new Request(REPORTS_URL), COOKIES);
		expect(request.headers.has('X-XSRF-TOKEN')).toBe(false);
	});

	it('sends no header when the cookie is absent', () => {
		const request = withCsrfHeader(new Request(REPORTS_URL, { method: 'POST' }), '');
		expect(request.headers.has('X-XSRF-TOKEN')).toBe(false);
	});
});

describe('needsCsrfCookie', () => {
	it('fetches the cookie before the first unsafe request of a fresh browser', () => {
		expect(needsCsrfCookie('POST', 'other=1')).toBe(true);
	});

	it('skips the fetch once the cookie exists or for safe methods', () => {
		expect(needsCsrfCookie('POST', COOKIES)).toBe(false);
		expect(needsCsrfCookie('GET', '')).toBe(false);
	});
});
