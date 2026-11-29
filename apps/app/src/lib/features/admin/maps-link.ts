import type { GeoPoint } from '#lib/features/pedagang/vendor-api.ts';

const NUMBER = String.raw`(-?\d{1,3}(?:\.\d+)?)`;
const PATTERNS: readonly RegExp[] = [
	new RegExp(String.raw`!3d${NUMBER}!4d${NUMBER}`),
	new RegExp(String.raw`@${NUMBER},${NUMBER}`),
	new RegExp(String.raw`/(?:search|place)/${NUMBER},(?:\s|\+|%20)*${NUMBER}`),
	new RegExp(String.raw`[?&](?:q|query|ll|destination|center)=${NUMBER}(?:,|%2C)\s*${NUMBER}`, 'i'),
	new RegExp(String.raw`^\s*${NUMBER}\s*,\s*${NUMBER}\s*$`)
];
const MAX_LAT = 90;
const MAX_LNG = 180;
const SHORT_HOSTS = ['maps.app.goo.gl', 'goo.gl'];

function valid(lat: number, lng: number): boolean {
	return Math.abs(lat) <= MAX_LAT && Math.abs(lng) <= MAX_LNG;
}

export function pointFromMapsLink(text: string): GeoPoint | undefined {
	for (const pattern of PATTERNS) {
		const match = pattern.exec(text);
		const lat = Number(match?.[1]);
		const lng = Number(match?.[2]);
		if (match && valid(lat, lng)) return { lat, lng };
	}
	return undefined;
}

export function isShortMapsLink(text: string): boolean {
	try {
		return SHORT_HOSTS.includes(new URL(text.trim()).hostname);
	} catch {
		return false;
	}
}
