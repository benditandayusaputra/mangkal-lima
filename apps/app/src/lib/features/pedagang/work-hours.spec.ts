import { describe, expect, it } from 'vitest';
import { isValidWorkRange, toggleDay, workMinutes } from './work-hours';

describe('work hours', () => {
	it('measures a normal day', () => {
		expect(workMinutes('06:00', '17:00')).toBe(660);
	});

	it('EC_03 measures a shift that crosses midnight', () => {
		expect(workMinutes('18:00', '02:00')).toBe(480);
		expect(isValidWorkRange('18:00', '02:00')).toBe(true);
	});

	it('EC_04 rejects work shorter than 60 minutes', () => {
		expect(isValidWorkRange('06:00', '06:59')).toBe(false);
		expect(isValidWorkRange('06:00', '06:00')).toBe(false);
		expect(isValidWorkRange('06:00', '07:00')).toBe(true);
	});

	it('toggles a day and keeps week order', () => {
		expect(toggleDay(['FRIDAY'], 'MONDAY')).toEqual(['MONDAY', 'FRIDAY']);
		expect(toggleDay(['MONDAY', 'FRIDAY'], 'MONDAY')).toEqual(['FRIDAY']);
	});
});
