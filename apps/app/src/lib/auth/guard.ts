import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';
import { ApiError } from '#lib/api/errors.ts';
import { fetchMe, type Role, type SessionUser } from './auth-api';
import { homeFor, redirectFor, type HomeRoute } from './roles';

const SEE_OTHER = 303;

export interface RoleCheck {
	readonly user?: SessionUser;
	readonly target?: HomeRoute | '/(public)/masuk';
}

export async function checkRole(allowed: readonly Role[]): Promise<RoleCheck> {
	try {
		const user = await fetchMe();
		return { user, target: redirectFor(user, allowed) };
	} catch (error) {
		const signedOut = error instanceof ApiError && error.code === 'UNAUTHENTICATED';
		return signedOut ? { target: '/(public)/masuk' } : {};
	}
}

export async function requireRole(allowed: readonly Role[]): Promise<SessionUser | undefined> {
	const { user, target } = await checkRole(allowed);
	if (target !== undefined) redirect(SEE_OTHER, resolve(target));
	return user;
}

export async function redirectSignedIn(): Promise<void> {
	let user: SessionUser;
	try {
		user = await fetchMe();
	} catch (error) {
		if (error instanceof ApiError) return;
		throw error;
	}
	redirect(SEE_OTHER, resolve(homeFor(user)));
}
