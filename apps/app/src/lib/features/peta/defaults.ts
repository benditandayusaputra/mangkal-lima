import type { DayType, HeatFilter } from './map-api';

const JAKARTA_TIME = new Intl.DateTimeFormat('en-US', {
	timeZone: 'Asia/Jakarta',
	hour: 'numeric',
	hourCycle: 'h23',
	weekday: 'short'
});

export interface JakartaMoment {
	readonly hour: number;
	readonly weekday: string;
}

export function jakartaMoment(date: Date): JakartaMoment {
	const parts = JAKARTA_TIME.formatToParts(date);
	const part = (type: Intl.DateTimeFormatPartTypes) =>
		parts.find((item) => item.type === type)?.value ?? '';
	return { hour: Number(part('hour')), weekday: part('weekday') };
}

export function dayTypeOf(weekday: string): DayType {
	if (weekday === 'Sat') return 'SATURDAY';
	if (weekday === 'Sun') return 'SUNDAY';
	return 'WEEKDAY';
}

export function initialFilter(now = new Date()): HeatFilter {
	const { hour, weekday } = jakartaMoment(now);
	return { product: 'KOPI', dayType: dayTypeOf(weekday), hour };
}
