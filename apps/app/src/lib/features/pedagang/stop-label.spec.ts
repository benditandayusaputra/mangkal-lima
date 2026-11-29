import { describe, expect, it } from 'vitest';
import { splitStopLabel } from './stop-label';

describe('splitStopLabel', () => {
	it('puts the landmark first and keeps the position as detail', () => {
		expect(splitStopLabel('depan SD Tebet Barat 01')).toEqual({
			place: 'SD Tebet Barat 01',
			whereabouts: ['depan SD Tebet Barat 01']
		});
	});

	it('splits a nearby landmark into its own detail', () => {
		expect(splitStopLabel('ujung Gang Mawar dekat masjid')).toEqual({
			place: 'Gang Mawar',
			whereabouts: ['ujung Gang Mawar', 'dekat masjid']
		});
		expect(splitStopLabel('Gang Kenanga belakang puskesmas')).toEqual({
			place: 'Gang Kenanga',
			whereabouts: ['belakang puskesmas']
		});
	});

	it('keeps a plain place name as is', () => {
		expect(splitStopLabel('Lokbin Tebet Timur')).toEqual({
			place: 'Lokbin Tebet Timur',
			whereabouts: []
		});
		expect(splitStopLabel('taman lingkungan RW 05').place).toBe('Taman lingkungan RW 05');
	});
});
