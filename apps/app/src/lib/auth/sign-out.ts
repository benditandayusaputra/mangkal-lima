import { clearOfflineData } from '#lib/features/pedagang/offline-store.ts';
import { logout } from './auth-api';

export async function signOut(): Promise<void> {
	await logout();
	await clearOfflineData();
}
