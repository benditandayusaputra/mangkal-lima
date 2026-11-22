import { ApiError } from '#lib/api/errors.ts';
import { consumeLink } from '#lib/auth/auth-api.ts';
import { passkeySupported } from '#lib/auth/passkey.ts';

export type LinkStep = 'working' | 'offer' | 'unsupported' | 'done' | 'expired' | 'error';

const TOKEN_PATTERN = /^[A-Za-z0-9_-]{43}$/;
const EXPIRED_CODES = new Set(['LINK_EXPIRED', 'NOT_FOUND', 'VALIDATION_FAILED']);

export function isLinkToken(token: string): boolean {
	return TOKEN_PATTERN.test(token);
}

export function stepForError(error: unknown): LinkStep {
	return error instanceof ApiError && EXPIRED_CODES.has(error.code) ? 'expired' : 'error';
}

export async function signInWithLink(token: string): Promise<LinkStep> {
	if (!isLinkToken(token)) return 'expired';
	try {
		const user = await consumeLink(token);
		if (user.hasPasskey) return 'done';
	} catch (error) {
		return stepForError(error);
	}
	return (await passkeySupported()) ? 'offer' : 'unsupported';
}
