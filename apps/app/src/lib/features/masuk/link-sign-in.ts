import { ApiError } from '#lib/api/errors.ts';
import { consumeLink, fetchMe, type SessionUser } from '#lib/auth/auth-api.ts';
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

async function isSignedInVendor(): Promise<boolean> {
	try {
		return (await fetchMe()).role === 'VENDOR';
	} catch {
		return false;
	}
}

export async function signInWithLink(token: string): Promise<LinkStep> {
	if (!isLinkToken(token)) return (await isSignedInVendor()) ? 'done' : 'expired';
	let user: SessionUser;
	try {
		user = await consumeLink(token);
	} catch (error) {
		const step = stepForError(error);
		return step === 'expired' && (await isSignedInVendor()) ? 'done' : step;
	}
	if (user.hasPasskey) return 'done';
	return (await passkeySupported()) ? 'offer' : 'unsupported';
}
