import { requireRole } from '#lib/auth/guard.ts';
import { STAFF_ROLES } from '#lib/auth/roles.ts';
import type { LayoutLoad } from './$types';

export const load: LayoutLoad = async () => ({ user: await requireRole(STAFF_ROLES) });
