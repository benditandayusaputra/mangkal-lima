import { describe, expect, it } from 'vitest';
import { emptyAdminUser, toAdminUserRequest, type AdminUserForm } from './admin-users';

const valid: AdminUserForm = {
	displayName: '  Admin Tebet  ',
	email: ' Admin@Mangkal.ID ',
	password: 'sandi-panjang-sekali',
	role: 'SUPERADMIN'
};

describe('toAdminUserRequest', () => {
	it('trims the name and normalises the email', () => {
		expect(toAdminUserRequest(valid)).toEqual({
			value: {
				displayName: 'Admin Tebet',
				email: 'admin@mangkal.id',
				password: 'sandi-panjang-sekali',
				role: 'SUPERADMIN'
			}
		});
	});

	it('rejects an empty name', () => {
		expect(toAdminUserRequest(emptyAdminUser())).toEqual({ error: 'admin.form.error.name' });
	});

	it('rejects an email without a domain', () => {
		expect(toAdminUserRequest({ ...valid, email: 'admin@mangkal' })).toEqual({
			error: 'admin.users.error.email'
		});
	});

	it('rejects a password shorter than ten characters', () => {
		expect(toAdminUserRequest({ ...valid, password: '123456789' })).toEqual({
			error: 'admin.users.error.password'
		});
	});
});
