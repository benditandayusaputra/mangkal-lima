import { ApiError } from '#lib/api/errors.ts';
import { feedback } from '#lib/components/feedback.svelte.ts';
import type { GeoPoint } from '#lib/features/pedagang/vendor-api.ts';
import { t } from '#lib/i18n/messages.ts';

export interface Bounds {
	readonly west: number;
	readonly south: number;
	readonly east: number;
	readonly north: number;
}

export function isInside(point: GeoPoint, bounds: Bounds): boolean {
	return (
		point.lat >= bounds.south &&
		point.lat <= bounds.north &&
		point.lng >= bounds.west &&
		point.lng <= bounds.east
	);
}

export function warnOutsideServiceArea(): void {
	feedback.show({
		tone: 'danger',
		icon: 'pin',
		title: t('errors.outsideServiceArea'),
		body: t('companion.form.outsideBody')
	});
}

export function isOutsideServiceArea(error: unknown): boolean {
	return error instanceof ApiError && error.code === 'OUTSIDE_SERVICE_AREA';
}
