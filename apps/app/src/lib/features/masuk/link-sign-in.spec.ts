import { describe, expect, it } from 'vitest';
import { ApiError } from '#lib/api/errors.ts';
import { isLinkToken, stepForError } from './link-sign-in';

describe('isLinkToken', () => {
	it('accepts the 43 character base64url token from the link', () => {
		expect(isLinkToken('a'.repeat(43))).toBe(true);
		expect(isLinkToken('Ab0_-'.repeat(8) + 'xyz')).toBe(true);
	});

	it('rejects anything else before calling the API', () => {
		expect(isLinkToken('short')).toBe(false);
		expect(isLinkToken('a'.repeat(42) + '!')).toBe(false);
	});
});

describe('stepForError', () => {
	it('treats used or old links as expired', () => {
		expect(stepForError(new ApiError(410, 'LINK_EXPIRED'))).toBe('expired');
		expect(stepForError(new ApiError(404, 'NOT_FOUND'))).toBe('expired');
	});

	it('keeps other failures retryable', () => {
		expect(stepForError(new ApiError(503, 'UPSTREAM_UNAVAILABLE'))).toBe('error');
		expect(stepForError(new TypeError('offline'))).toBe('error');
	});
});
