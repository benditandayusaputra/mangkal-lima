import type { AdminUserRequest } from './admin-api';
import type { Result } from './admin-forms';

export type AdminRole = AdminUserRequest['role'];

export interface AdminUserForm {
	displayName: string;
	email: string;
	password: string;
	role: AdminRole;
}

export const ADMIN_USER_ROLES: readonly AdminRole[] = ['ADMIN', 'SUPERADMIN'];
export const NAME_MAX = 80;
export const EMAIL_MAX = 254;
export const PASSWORD_MIN = 10;
export const PASSWORD_MAX = 128;

const EMAIL_SHAPE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function emptyAdminUser(): AdminUserForm {
	return { displayName: '', email: '', password: '', role: 'ADMIN' };
}

export function toAdminUserRequest(form: AdminUserForm): Result<AdminUserRequest> {
	const displayName = form.displayName.trim();
	const email = form.email.trim().toLowerCase();
	if (displayName === '' || displayName.length > NAME_MAX) {
		return { error: 'admin.form.error.name' };
	}
	if (!EMAIL_SHAPE.test(email) || email.length > EMAIL_MAX) {
		return { error: 'admin.users.error.email' };
	}
	if (form.password.length < PASSWORD_MIN || form.password.length > PASSWORD_MAX) {
		return { error: 'admin.users.error.password' };
	}
	if (!ADMIN_USER_ROLES.includes(form.role)) return { error: 'admin.users.error.role' };
	return { value: { displayName, email, password: form.password, role: form.role } };
}
