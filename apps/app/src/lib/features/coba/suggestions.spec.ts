import { describe, expect, it } from 'vitest';
import { dayKind } from './suggestions';

describe('dayKind', () => {
	it('treats Saturday and Sunday as the weekend', () => {
		expect(dayKind('2026-11-28')).toBe('weekend');
		expect(dayKind('2026-11-29')).toBe('weekend');
	});

	it('treats Monday to Friday as weekdays', () => {
		expect(dayKind('2026-11-30')).toBe('weekday');
		expect(dayKind('2026-11-27')).toBe('weekday');
	});
});
