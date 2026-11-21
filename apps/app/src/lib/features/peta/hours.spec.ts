import { describe, expect, it } from 'vitest';
import { formatHour, spokenHour } from './hours';

describe('formatHour', () => {
	it('pads the hour and uses a dot separator', () => {
		expect(formatHour(7)).toBe('07.00');
		expect(formatHour(18)).toBe('18.00');
	});
});

describe('spokenHour', () => {
	it.each([
		[7, 'jam tujuh pagi'],
		[4, 'jam empat pagi'],
		[11, 'jam sebelas siang'],
		[12, 'jam dua belas siang'],
		[13, 'jam satu siang'],
		[15, 'jam tiga sore'],
		[18, 'jam enam malam'],
		[0, 'jam dua belas malam'],
		[3, 'jam tiga malam']
	])('reads %i as "%s"', (hour, spoken) => {
		expect(spokenHour(hour)).toBe(spoken);
	});
});
