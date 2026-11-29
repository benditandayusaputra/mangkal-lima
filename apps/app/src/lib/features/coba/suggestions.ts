import type { MessageKey } from '#lib/i18n/messages.ts';

const SATURDAY = 6;
const SUNDAY = 0;
const NOON = 'T12:00:00+07:00';

export type DayKind = 'weekday' | 'weekend';

export function dayKind(isoDate: string): DayKind {
	const weekday = new Date(`${isoDate}${NOON}`).getUTCDay();
	return weekday === SATURDAY || weekday === SUNDAY ? 'weekend' : 'weekday';
}

export const DAY_TIP: Readonly<Record<DayKind, MessageKey>> = {
	weekday: 'coba.suggest.tip.weekday',
	weekend: 'coba.suggest.tip.weekend'
};
