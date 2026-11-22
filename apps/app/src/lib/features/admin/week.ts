const DAY_MS = 86_400_000;
const WEEK_DAYS = 7;
const NOON_UTC = 'T12:00:00Z';
const ISO_DATE_LENGTH = 10;

export interface Week {
	readonly from: string;
	readonly to: string;
}

function toIso(time: number): string {
	return new Date(time).toISOString().slice(0, ISO_DATE_LENGTH);
}

export function weekOf(date: string): Week {
	const day = Date.parse(`${date}${NOON_UTC}`);
	const sinceMonday = (new Date(day).getUTCDay() + WEEK_DAYS - 1) % WEEK_DAYS;
	const monday = day - sinceMonday * DAY_MS;
	return { from: toIso(monday), to: toIso(monday + (WEEK_DAYS - 1) * DAY_MS) };
}

export function shiftWeek(week: Week, weeks: number): Week {
	return weekOf(toIso(Date.parse(`${week.from}${NOON_UTC}`) + weeks * WEEK_DAYS * DAY_MS));
}
