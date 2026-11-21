import { describe, expect, it } from 'vitest';
import { dayTypeOf, jakartaMoment } from './defaults';

describe('jakartaMoment', () => {
	it('reads the hour and weekday in Asia/Jakarta', () => {
		expect(jakartaMoment(new Date('2026-11-21T23:30:00Z'))).toEqual({ hour: 6, weekday: 'Sun' });
	});
});

describe('dayTypeOf', () => {
	it('maps weekends and weekdays', () => {
		expect(dayTypeOf('Sat')).toBe('SATURDAY');
		expect(dayTypeOf('Sun')).toBe('SUNDAY');
		expect(dayTypeOf('Wed')).toBe('WEEKDAY');
	});
});
