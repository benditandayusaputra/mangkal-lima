import { requireRole } from '#lib/auth/guard.ts';
import type { PageLoad } from './$types';

export const load: PageLoad = async () => ({ user: await requireRole(['SUPERADMIN']) });
