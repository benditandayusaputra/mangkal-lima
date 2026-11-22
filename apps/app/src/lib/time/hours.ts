import { t } from '#lib/i18n/messages.ts';

export const FIRST_HOUR = 0;
export const LAST_HOUR = 23;

const HOUR_DIGITS = 2;
const HOURS_PER_HALF_DAY = 12;
const MORNING_START = 4;
const MIDDAY_START = 11;
const AFTERNOON_START = 15;
const EVENING_START = 18;

const HOUR_WORDS = [
	'hour.word.12',
	'hour.word.1',
	'hour.word.2',
	'hour.word.3',
	'hour.word.4',
	'hour.word.5',
	'hour.word.6',
	'hour.word.7',
	'hour.word.8',
	'hour.word.9',
	'hour.word.10',
	'hour.word.11'
] as const;

export type DayPartKey =
	'hour.part.pagi' | 'hour.part.siang' | 'hour.part.sore' | 'hour.part.malam';

export function formatHour(hour: number): string {
	return `${String(hour).padStart(HOUR_DIGITS, '0')}.00`;
}

export function dayPart(hour: number): DayPartKey {
	if (hour < MORNING_START || hour >= EVENING_START) return 'hour.part.malam';
	if (hour < MIDDAY_START) return 'hour.part.pagi';
	if (hour < AFTERNOON_START) return 'hour.part.siang';
	return 'hour.part.sore';
}

export function spokenHour(hour: number): string {
	return t('hour.spoken', {
		hour: t(HOUR_WORDS[hour % HOURS_PER_HALF_DAY] ?? 'hour.word.12'),
		part: t(dayPart(hour))
	});
}
