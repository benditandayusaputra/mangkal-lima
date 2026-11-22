import { describe, expect, it } from 'vitest';
import { buttonLook, mapsUrl } from './chat';

describe('buttonLook', () => {
	it('colours report buttons by their value', () => {
		expect(buttonLook('REPORT:stop-1:1')).toEqual({ icon: 'up', tone: 'success' });
		expect(buttonLook('REPORT:stop-1:0')).toEqual({ icon: 'flat', tone: 'info' });
		expect(buttonLook('REPORT:stop-1:-1')).toEqual({ icon: 'down', tone: 'danger' });
	});

	it('gives commands a matching icon', () => {
		expect(buttonLook('LISTEN').icon).toBe('speaker');
		expect(buttonLook('DAY_OFF').icon).toBe('calendarOff');
	});

	it('leaves unknown buttons plain', () => {
		expect(buttonLook('REASON:r1:HUJAN')).toEqual({ icon: undefined, tone: 'neutral' });
	});
});

describe('mapsUrl', () => {
	it('points at the coordinates', () => {
		expect(mapsUrl(-6.2321, 106.8497)).toBe(
			'https://www.google.com/maps/search/?api=1&query=-6.2321,106.8497'
		);
	});
});
