import { t, type MessageKey } from '#lib/i18n/messages.ts';
import { dayPart } from '#lib/time/hours.ts';

const TIME_ZONE = 'Asia/Jakarta';
const NOON = 'T12:00:00+07:00';

const SHORT_DAY = new Intl.DateTimeFormat('id-ID', {
	weekday: 'long',
	day: 'numeric',
	month: 'short',
	timeZone: TIME_ZONE
});
const LONG_DAY = new Intl.DateTimeFormat('id-ID', {
	weekday: 'long',
	day: 'numeric',
	month: 'long',
	timeZone: TIME_ZONE
});
const FULL_DATE = new Intl.DateTimeFormat('id-ID', {
	day: 'numeric',
	month: 'long',
	year: 'numeric',
	timeZone: TIME_ZONE
});
const ISO_DATE = new Intl.DateTimeFormat('en-CA', { timeZone: TIME_ZONE });
const CLOCK = new Intl.DateTimeFormat('id-ID', {
	hour: '2-digit',
	minute: '2-digit',
	hourCycle: 'h23',
	timeZone: TIME_ZONE
});
const HOUR = new Intl.DateTimeFormat('en-US', {
	hour: 'numeric',
	hourCycle: 'h23',
	timeZone: TIME_ZONE
});

const GREETINGS: Readonly<Record<ReturnType<typeof dayPart>, MessageKey>> = {
	'hour.part.pagi': 'vendor.greeting.pagi',
	'hour.part.siang': 'vendor.greeting.siang',
	'hour.part.sore': 'vendor.greeting.sore',
	'hour.part.malam': 'vendor.greeting.malam'
};

export function clockLabel(clock: string): string {
	return clock.replace(':', '.');
}

export function dayLabel(date: string, long = false): string {
	return (long ? LONG_DAY : SHORT_DAY).format(new Date(`${date}${NOON}`));
}

export function fullDate(instant: string): string {
	return FULL_DATE.format(new Date(instant));
}

export function jakartaDate(now: number): string {
	return ISO_DATE.format(now);
}

export function jakartaClock(now: number): string {
	return CLOCK.format(now).replace(':', '.');
}

export function greeting(now: number): string {
	return t(GREETINGS[dayPart(Number(HOUR.format(now)))]);
}
