import { redirectSignedIn } from '#lib/auth/guard.ts';
import type { PageLoad } from './$types';

export const load: PageLoad = async () => {
	await redirectSignedIn();
};
