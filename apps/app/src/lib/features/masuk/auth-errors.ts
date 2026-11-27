import { ApiError } from '#lib/api/errors.ts';
import type { MessageKey } from '#lib/i18n/messages.ts';

const SIGN_IN_FAILED = new Set(['UNAUTHENTICATED', 'VALIDATION_FAILED', 'NOT_FOUND', 'FORBIDDEN']);
const REGISTER_FAILED = new Set(['CONFLICT', 'VALIDATION_FAILED']);

function shared(error: unknown): MessageKey | undefined {
	if (!(error instanceof ApiError)) return 'errors.generic';
	if (error.code === 'RATE_LIMITED') return 'errors.rateLimited';
	return undefined;
}

export function signInErrorKey(error: unknown): MessageKey {
	const key = shared(error);
	if (key !== undefined) return key;
	const { code } = error as ApiError;
	if (code === 'PASSKEY_REQUIRED') return 'errors.passkeyRequired';
	return SIGN_IN_FAILED.has(code) ? 'auth.signIn.failed' : 'errors.generic';
}

export function registerErrorKey(error: unknown): MessageKey {
	const key = shared(error);
	if (key !== undefined) return key;
	const { code, fieldErrors } = error as ApiError;
	if (fieldErrors.some((field) => field.field === 'password')) return 'auth.register.weakPassword';
	return REGISTER_FAILED.has(code) ? 'auth.register.failed' : 'errors.generic';
}
