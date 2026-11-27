import { describe, expect, it } from 'vitest';
import { ApiError } from '#lib/api/errors.ts';
import { registerErrorKey, signInErrorKey } from './auth-errors';

describe('signInErrorKey', () => {
	it('uses one message for a wrong email or a wrong password', () => {
		expect(signInErrorKey(new ApiError(401, 'UNAUTHENTICATED'))).toBe('auth.signIn.failed');
		expect(signInErrorKey(new ApiError(404, 'NOT_FOUND'))).toBe('auth.signIn.failed');
	});

	it('explains passkey-only accounts and rate limits', () => {
		expect(signInErrorKey(new ApiError(403, 'PASSKEY_REQUIRED'))).toBe('errors.passkeyRequired');
		expect(signInErrorKey(new ApiError(429, 'RATE_LIMITED'))).toBe('errors.rateLimited');
	});

	it('falls back to the general message for network failures', () => {
		expect(signInErrorKey(new TypeError('Failed to fetch'))).toBe('errors.generic');
	});
});

describe('registerErrorKey', () => {
	it('does not reveal whether the email is taken', () => {
		expect(registerErrorKey(new ApiError(409, 'CONFLICT'))).toBe('auth.register.failed');
		expect(registerErrorKey(new ApiError(400, 'VALIDATION_FAILED'))).toBe('auth.register.failed');
		const weak = new ApiError(422, 'VALIDATION_FAILED', [{ field: 'password', message: 'umum' }]);
		expect(registerErrorKey(weak)).toBe('auth.register.weakPassword');
	});
});
