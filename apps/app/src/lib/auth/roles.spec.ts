import { describe, expect, it } from 'vitest';
import type { SessionUser } from './auth-api';
import { homeFor, redirectFor, STAFF_ROLES } from './roles';

function user(overrides: Partial<SessionUser> = {}): SessionUser {
	return {
		id: 'u1',
		role: 'COMPANION',
		displayName: 'Sari',
		hasPasskey: false,
		passkeyRequired: false,
		...overrides
	};
}

describe('homeFor', () => {
	it('sends each role to its own area', () => {
		expect(homeFor(user({ role: 'VENDOR' }))).toBe('/(vendor)/p');
		expect(homeFor(user({ role: 'COMPANION' }))).toBe('/(companion)/pendamping');
		expect(homeFor(user({ role: 'SUPERADMIN' }))).toBe('/(admin)/admin');
	});

	it('asks an admin without a passkey to add one first', () => {
		expect(homeFor(user({ role: 'ADMIN', passkeyRequired: true }))).toBe('/(account)/akun');
		expect(homeFor(user({ role: 'ADMIN', passkeyRequired: true, hasPasskey: true }))).toBe(
			'/(admin)/admin'
		);
	});
});

describe('redirectFor', () => {
	it('lets allowed roles through', () => {
		expect(redirectFor(user(), STAFF_ROLES)).toBeUndefined();
	});

	it('sends other roles to their home', () => {
		expect(redirectFor(user({ role: 'VENDOR' }), STAFF_ROLES)).toBe('/(vendor)/p');
		expect(redirectFor(user({ role: 'COMPANION' }), ['ADMIN'])).toBe('/(companion)/pendamping');
	});
});
