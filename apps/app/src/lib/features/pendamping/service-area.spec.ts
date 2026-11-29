import { describe, expect, it } from 'vitest';
import meta from '../../../../../../docs/api/examples/map-meta.json' with { type: 'json' };
import { DEMO_POSITION } from '#lib/features/pedagang/geolocation.ts';
import { isInside } from './service-area';

const { bounds } = meta.body;

describe('isInside', () => {
	it('accepts the demo location in Tebet', () => {
		expect(isInside(DEMO_POSITION, bounds)).toBe(true);
	});

	it('rejects a point outside South Jakarta', () => {
		expect(isInside({ lat: -6.9175, lng: 107.6191 }, bounds)).toBe(false);
		expect(isInside({ lat: -6.1, lng: 106.8 }, bounds)).toBe(false);
	});
});
