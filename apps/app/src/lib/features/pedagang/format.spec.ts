import { describe, expect, it } from 'vitest';
import { clockLabel, dayLabel, greeting, jakartaClock, jakartaDate } from './format';

const at = (iso: string) => Date.parse(iso);

describe('format', () => {
	it('writes clock times with a dot', () => {
		expect(clockLabel('06:00')).toBe('06.00');
	});

	it('names the day in Indonesian', () => {
		expect(dayLabel('2026-11-28')).toBe('Sabtu, 28 Nov');
		expect(dayLabel('2026-11-28', true)).toBe('Sabtu, 28 November');
	});

	it('reads date and clock in Jakarta time', () => {
		const lateUtc = at('2026-11-21T23:05:00Z');
		expect(jakartaDate(lateUtc)).toBe('2026-11-22');
		expect(jakartaClock(lateUtc)).toBe('06.05');
	});

	it('greets by Jakarta day part', () => {
		expect(greeting(at('2026-11-22T06:00:00+07:00'))).toBe('Selamat pagi,');
		expect(greeting(at('2026-11-22T19:00:00+07:00'))).toBe('Selamat malam,');
	});
});
