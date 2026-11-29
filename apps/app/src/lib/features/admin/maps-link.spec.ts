import { describe, expect, it } from 'vitest';
import { isShortMapsLink, pointFromMapsLink } from './maps-link';

describe('pointFromMapsLink', () => {
	it('prefers the pinned place over the camera position', () => {
		const url =
			'https://www.google.com/maps/place/SDN+Tebet+Barat/@-6.2330,106.8480,17z/data=!3m1!4b1!4m6!3m5!1s0x0:0x0!8m2!3d-6.2321!4d106.8497';
		expect(pointFromMapsLink(url)).toEqual({ lat: -6.2321, lng: 106.8497 });
	});

	it('reads the camera position of a map view', () => {
		expect(pointFromMapsLink('https://www.google.com/maps/@-6.2297,106.8532,16z')).toEqual({
			lat: -6.2297,
			lng: 106.8532
		});
	});

	it('reads query and direction links', () => {
		expect(pointFromMapsLink('https://maps.google.com/?q=-6.2297,106.8532')).toEqual({
			lat: -6.2297,
			lng: 106.8532
		});
		expect(
			pointFromMapsLink('https://www.google.com/maps/dir/?api=1&destination=-6.2321%2C106.8497')
		).toEqual({ lat: -6.2321, lng: 106.8497 });
	});

	it('reads a search link opened from a short link', () => {
		expect(
			pointFromMapsLink('https://www.google.com/maps/search/-6.2297,+106.8532?entry=tts')
		).toEqual({ lat: -6.2297, lng: 106.8532 });
	});

	it('accepts a pasted coordinate pair', () => {
		expect(pointFromMapsLink('-6.2297, 106.8532')).toEqual({ lat: -6.2297, lng: 106.8532 });
	});

	it('rejects text without coordinates', () => {
		expect(pointFromMapsLink('https://www.google.com/maps/place/Tebet')).toBeUndefined();
		expect(pointFromMapsLink('-95, 106')).toBeUndefined();
	});
});

describe('isShortMapsLink', () => {
	it('spots shortened share links', () => {
		expect(isShortMapsLink('https://maps.app.goo.gl/AbCdEf')).toBe(true);
		expect(isShortMapsLink('https://www.google.com/maps/@-6.2,106.8,16z')).toBe(false);
		expect(isShortMapsLink('bukan tautan')).toBe(false);
	});
});
