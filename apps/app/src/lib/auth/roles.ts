import type { Role, SessionUser } from './auth-api';

export type HomeRoute =
	'/(vendor)/p' | '/(companion)/pendamping' | '/(admin)/admin' | '/(account)/akun';

const HOME_BY_ROLE: Readonly<Record<Role, HomeRoute>> = {
	VENDOR: '/(vendor)/p',
	COMPANION: '/(companion)/pendamping',
	ADMIN: '/(admin)/admin',
	SUPERADMIN: '/(admin)/admin'
};

export const STAFF_ROLES: readonly Role[] = ['COMPANION', 'ADMIN', 'SUPERADMIN'];
export const ADMIN_ROLES: readonly Role[] = ['ADMIN', 'SUPERADMIN'];

export function needsPasskeySetup(user: SessionUser): boolean {
	return user.passkeyRequired && !user.hasPasskey;
}

export function homeFor(user: SessionUser): HomeRoute {
	return needsPasskeySetup(user) ? '/(account)/akun' : HOME_BY_ROLE[user.role];
}

export function roleHome(role: Role): HomeRoute {
	return HOME_BY_ROLE[role];
}

export function redirectFor(user: SessionUser, allowed: readonly Role[]): HomeRoute | undefined {
	return allowed.includes(user.role) ? undefined : HOME_BY_ROLE[user.role];
}
