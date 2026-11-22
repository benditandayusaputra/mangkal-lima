const PERCENT = 100;
const DECIMALS = 2;
const DATE_TIME = new Intl.DateTimeFormat('id-ID', {
	day: 'numeric',
	month: 'short',
	hour: '2-digit',
	minute: '2-digit',
	hourCycle: 'h23',
	timeZone: 'Asia/Jakarta'
});
const SHORT_DATE = new Intl.DateTimeFormat('id-ID', {
	day: 'numeric',
	month: 'long',
	timeZone: 'Asia/Jakarta'
});
const NUMBER = new Intl.NumberFormat('id-ID', { maximumFractionDigits: DECIMALS });

export function percent(share: number): string {
	return `${String(Math.round(share * PERCENT))}%`;
}

export function decimal(value: number): string {
	return NUMBER.format(value);
}

export function dateTime(instant: string): string {
	return DATE_TIME.format(new Date(instant)).replace(':', '.');
}

export function shortDate(date: string): string {
	return SHORT_DATE.format(new Date(`${date}T12:00:00+07:00`));
}
