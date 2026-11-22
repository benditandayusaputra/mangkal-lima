import type { WorkDay } from './vendor-api';

const MINUTES_PER_HOUR = 60;
const MINUTES_PER_DAY = 1440;
export const MIN_WORK_MINUTES = 60;

export const WEEK: readonly WorkDay[] = [
	'MONDAY',
	'TUESDAY',
	'WEDNESDAY',
	'THURSDAY',
	'FRIDAY',
	'SATURDAY',
	'SUNDAY'
];

function minutesOf(clock: string): number {
	const [hours = 0, minutes = 0] = clock.split(':').map(Number);
	return hours * MINUTES_PER_HOUR + minutes;
}

export function workMinutes(start: string, end: string): number {
	return (minutesOf(end) - minutesOf(start) + MINUTES_PER_DAY) % MINUTES_PER_DAY;
}

export function isValidWorkRange(start: string, end: string): boolean {
	return workMinutes(start, end) >= MIN_WORK_MINUTES;
}

export function toggleDay(days: readonly WorkDay[], day: WorkDay): WorkDay[] {
	const next = days.includes(day) ? days.filter((item) => item !== day) : [...days, day];
	return WEEK.filter((item) => next.includes(item));
}
