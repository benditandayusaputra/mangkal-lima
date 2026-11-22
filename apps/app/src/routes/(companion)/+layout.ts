import { requireRole } from '#lib/auth/guard.ts';
import type { LayoutLoad } from './$types';

export const load: LayoutLoad = async () => ({ user: await requireRole(['COMPANION']) });
