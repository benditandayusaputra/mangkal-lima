import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';
import { ApiError } from '#lib/api/errors.ts';
import { fetchMe, type Role, type SessionUser } from './auth-api';
import { redirectFor } from './roles';

const SEE_OTHER = 303;

export async function requireRole(allowed: readonly Role[]): Promise<SessionUser | undefined> {
	let user: SessionUser;
	try {
		user = await fetchMe();
	} catch (error) {
		if (error instanceof ApiError && error.code === 'UNAUTHENTICATED') {
			redirect(SEE_OTHER, resolve('/(public)/masuk'));
		}
		return undefined;
	}
	const target = redirectFor(user, allowed);
	if (target !== undefined) redirect(SEE_OTHER, resolve(target));
	return user;
}
