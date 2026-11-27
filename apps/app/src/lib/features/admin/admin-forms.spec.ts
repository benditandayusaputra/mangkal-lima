import { describe, expect, it } from 'vitest';
import {
	emptyEvent,
	emptyPartner,
	emptyStopPoint,
	fromJakartaInput,
	jakartaInput,
	partnerForm,
	toEventRequest,
	toPartnerRequest,
	toStopPointRequest
} from './admin-forms';
import partnersExample from '../../../../../../docs/api/examples/admin-partners.json' with { type: 'json' };
import type { Partner } from './admin-api';
import { shiftWeek, weekOf } from './week';

const TEBET = { lat: -6.2297, lng: 106.8532 };

describe('emptyEvent', () => {
	it('ends three hours after it starts so the form is valid as soon as it has a name and place', () => {
		const form = emptyEvent(Date.parse('2026-11-25T01:00:00Z'));
		expect([form.startsAt, form.endsAt]).toEqual(['2026-11-25T08:00', '2026-11-25T11:00']);
	});
});

describe('Jakarta date inputs', () => {
	it('round trips an instant through the datetime-local value', () => {
		expect(jakartaInput('2026-11-25T09:30:00Z')).toBe('2026-11-25T16:30');
		expect(fromJakartaInput('2026-11-25T16:30')).toBe('2026-11-25T16:30:00+07:00');
	});
});

describe('toEventRequest', () => {
	const valid = {
		...emptyEvent(Date.parse('2026-11-25T01:00:00Z')),
		...TEBET,
		name: ' Bazar RW 05 ',
		startsAt: '2026-11-28T16:00',
		endsAt: '2026-11-28T21:00'
	};

	it('builds the request with Jakarta times', () => {
		expect(toEventRequest(valid)).toEqual({
			value: {
				name: 'Bazar RW 05',
				center: TEBET,
				radiusM: 500,
				demandMultiplier: 1.5,
				startsAt: '2026-11-28T16:00:00+07:00',
				endsAt: '2026-11-28T21:00:00+07:00'
			}
		});
	});

	it('rejects missing places, odd radii and reversed times', () => {
		expect(toEventRequest({ ...valid, lat: null })).toEqual({ error: 'admin.form.error.location' });
		expect(toEventRequest({ ...valid, radiusM: 10 })).toEqual({ error: 'admin.form.error.radius' });
		expect(toEventRequest({ ...valid, multiplier: 4 })).toEqual({
			error: 'admin.form.error.multiplier'
		});
		expect(toEventRequest({ ...valid, endsAt: '2026-11-28T15:00' })).toEqual({
			error: 'admin.form.error.time'
		});
	});
});

describe('toStopPointRequest and toPartnerRequest', () => {
	it('requires a name and a location', () => {
		expect(toStopPointRequest({ ...emptyStopPoint(), ...TEBET })).toEqual({
			error: 'admin.form.error.name'
		});
		expect(
			toPartnerRequest({ ...emptyPartner(), label: 'Warung Bu Siti', ownerName: 'Siti' })
		).toEqual({ error: 'admin.form.error.location' });
	});

	it('drops empty optional fields', () => {
		const result = toPartnerRequest({
			...emptyPartner(),
			...TEBET,
			label: 'Teras Warung Bu Siti',
			ownerName: 'Siti',
			openFrom: '06:00',
			openTo: '14:00'
		});
		expect(result).toEqual({
			value: {
				label: 'Teras Warung Bu Siti',
				ownerName: 'Siti',
				contact: undefined,
				note: undefined,
				openFrom: '06:00',
				openTo: '14:00',
				capacity: undefined,
				feePerDay: undefined,
				sheltered: false,
				active: true,
				location: TEBET
			}
		});
	});
});

describe('partnerForm', () => {
	it('keeps shelter and capacity so an edit does not wipe them', () => {
		const [partner] = partnersExample.body.items as Partner[];
		expect(partner).toBeDefined();
		if (partner === undefined) return;
		const form = partnerForm(partner);
		expect([form.sheltered, form.capacity]).toEqual([true, 3]);
		const request = toPartnerRequest(form);
		expect(request).toMatchObject({ value: { sheltered: true, capacity: 3 } });
	});
});

describe('weekOf', () => {
	it('runs from Monday to Sunday', () => {
		expect(weekOf('2026-11-25')).toEqual({ from: '2026-11-23', to: '2026-11-29' });
		expect(weekOf('2026-11-29')).toEqual({ from: '2026-11-23', to: '2026-11-29' });
		expect(weekOf('2026-11-30')).toEqual({ from: '2026-11-30', to: '2026-12-06' });
	});

	it('moves whole weeks', () => {
		expect(shiftWeek(weekOf('2026-11-25'), -1)).toEqual({ from: '2026-11-16', to: '2026-11-22' });
	});
});
