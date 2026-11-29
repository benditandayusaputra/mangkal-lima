import { ApiError } from '#lib/api/errors.ts';
import { clearOfflineData } from '#lib/features/pedagang/offline-store.ts';
import { logout } from './auth-api';
import { viewer } from './viewer.svelte';

export async function signOut(): Promise<void> {
	await logout();
	viewer.forget();
	await clearOfflineData();
}

export async function endDeletedSession(): Promise<void> {
	try {
		await logout();
	} catch (error) {
		if (!(error instanceof ApiError)) throw error;
	}
	viewer.forget();
	await clearOfflineData();
}
