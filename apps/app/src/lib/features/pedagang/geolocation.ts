import type { GeoPoint } from './vendor-api';

const POSITION_TIMEOUT_MS = 15_000;
const POSITION_MAX_AGE_MS = 60_000;

export const DEMO_POSITION: GeoPoint = { lat: -6.2296, lng: 106.8513 };

export function currentPosition(): Promise<GeoPoint> {
	if (import.meta.env.VITE_API_MOCK === '1') return Promise.resolve(DEMO_POSITION);
	return new Promise((resolve, reject) => {
		if (!('geolocation' in navigator)) {
			reject(new Error('Geolocation unavailable'));
			return;
		}
		navigator.geolocation.getCurrentPosition(
			(position) => {
				resolve({ lat: position.coords.latitude, lng: position.coords.longitude });
			},
			(error) => {
				reject(new Error(error.message));
			},
			{ enableHighAccuracy: true, timeout: POSITION_TIMEOUT_MS, maximumAge: POSITION_MAX_AGE_MS }
		);
	});
}
