import type { IconName } from '#lib/components/icons.ts';
import type { MessageKey } from '#lib/i18n/messages.ts';
import { TONE_BADGE } from '#lib/features/pedagang/tones.ts';
import type { PlanStatus } from './companion-api';

export interface StatusLook {
	readonly icon: IconName;
	readonly label: MessageKey;
	readonly className: string;
}

const LOOKS: Readonly<Record<PlanStatus, StatusLook>> = {
	ACTIVE: { icon: 'pin', label: 'companion.status.ACTIVE', className: TONE_BADGE.success },
	SUPERSEDED: { icon: 'pin', label: 'companion.status.SUPERSEDED', className: TONE_BADGE.success },
	DAY_OFF: { icon: 'calendarOff', label: 'companion.status.DAY_OFF', className: TONE_BADGE.info },
	SOLD_OUT: { icon: 'cart', label: 'companion.status.SOLD_OUT', className: TONE_BADGE.accent },
	CANCELLED: { icon: 'ban', label: 'companion.status.CANCELLED', className: TONE_BADGE.danger }
};

const NO_PLAN: StatusLook = {
	icon: 'clock',
	label: 'companion.status.none',
	className: TONE_BADGE.neutral
};

export function statusLook(status: PlanStatus | undefined | null): StatusLook {
	return status ? LOOKS[status] : NO_PLAN;
}
