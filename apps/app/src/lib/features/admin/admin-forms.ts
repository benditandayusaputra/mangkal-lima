import type { MessageKey } from '#lib/i18n/messages.ts';
import type {
	AdminEvent,
	EventRequest,
	Partner,
	PartnerRequest,
	StopPoint,
	StopPointKind,
	StopPointRequest
} from './admin-api';

export type Result<Value> = { readonly value: Value } | { readonly error: MessageKey };

export interface LocationForm {
	lat: number | null;
	lng: number | null;
}

export interface EventForm extends LocationForm {
	name: string;
	radiusM: number | null;
	multiplier: number | null;
	startsAt: string;
	endsAt: string;
}

export interface StopPointForm extends LocationForm {
	label: string;
	kind: StopPointKind;
	capacity: number | null;
	sheltered: boolean;
	active: boolean;
}

export interface PartnerForm extends LocationForm {
	label: string;
	ownerName: string;
	contact: string;
	capacity: number | null;
	feePerDay: number | null;
	openFrom: string;
	openTo: string;
	note: string;
	sheltered: boolean;
	active: boolean;
}

export const STOP_POINT_KINDS: readonly StopPointKind[] = [
	'JALAN_LINGKUNGAN',
	'LOKBIN',
	'LOKSEM',
	'TITIK_MITRA'
];

const JAKARTA_OFFSET = '+07:00';
const INPUT_LENGTH = 16;
const MAX_LAT = 90;
const MAX_LNG = 180;
const RADIUS = { min: 50, max: 3000 } as const;
const MULTIPLIER = { min: 0, max: 3 } as const;
const JAKARTA = new Intl.DateTimeFormat('sv-SE', {
	timeZone: 'Asia/Jakarta',
	year: 'numeric',
	month: '2-digit',
	day: '2-digit',
	hour: '2-digit',
	minute: '2-digit',
	hourCycle: 'h23'
});

export function jakartaInput(instant: string | number): string {
	return JAKARTA.format(new Date(instant)).replace(' ', 'T').slice(0, INPUT_LENGTH);
}

export function fromJakartaInput(local: string): string {
	return `${local}:00${JAKARTA_OFFSET}`;
}

function inRange(value: number | null, min: number, max: number): value is number {
	return value !== null && Number.isFinite(value) && value >= min && value <= max;
}

export function toLocation(form: LocationForm): Result<{ lat: number; lng: number }> {
	if (!inRange(form.lat, -MAX_LAT, MAX_LAT) || !inRange(form.lng, -MAX_LNG, MAX_LNG)) {
		return { error: 'admin.form.error.location' };
	}
	return { value: { lat: form.lat, lng: form.lng } };
}

const DEFAULT_EVENT_HOURS = 3;
const HOUR_MS = 3_600_000;

export function emptyEvent(now: number): EventForm {
	const start = jakartaInput(now);
	return {
		name: '',
		lat: null,
		lng: null,
		radiusM: 500,
		multiplier: 1.5,
		startsAt: start,
		endsAt: jakartaInput(now + DEFAULT_EVENT_HOURS * HOUR_MS)
	};
}

export function eventForm(event: AdminEvent): EventForm {
	return {
		name: event.name,
		lat: event.center.lat,
		lng: event.center.lng,
		radiusM: event.radiusM,
		multiplier: event.demandMultiplier,
		startsAt: jakartaInput(event.startsAt),
		endsAt: jakartaInput(event.endsAt)
	};
}

export function toEventRequest(form: EventForm): Result<EventRequest> {
	const center = toLocation(form);
	if ('error' in center) return center;
	if (form.name.trim() === '') return { error: 'admin.form.error.name' };
	if (!inRange(form.radiusM, RADIUS.min, RADIUS.max)) return { error: 'admin.form.error.radius' };
	if (!inRange(form.multiplier, MULTIPLIER.min, MULTIPLIER.max)) {
		return { error: 'admin.form.error.multiplier' };
	}
	if (form.startsAt === '' || form.endsAt <= form.startsAt)
		return { error: 'admin.form.error.time' };
	return {
		value: {
			name: form.name.trim(),
			center: center.value,
			radiusM: Math.round(form.radiusM),
			demandMultiplier: form.multiplier,
			startsAt: fromJakartaInput(form.startsAt),
			endsAt: fromJakartaInput(form.endsAt)
		}
	};
}

export function emptyStopPoint(): StopPointForm {
	return {
		label: '',
		kind: 'JALAN_LINGKUNGAN',
		lat: null,
		lng: null,
		capacity: null,
		sheltered: false,
		active: true
	};
}

export function stopPointForm(point: StopPoint): StopPointForm {
	const { label, kind, sheltered, active } = point;
	return { label, kind, sheltered, active, ...point.location, capacity: point.capacity ?? null };
}

export function toStopPointRequest(form: StopPointForm): Result<StopPointRequest> {
	const location = toLocation(form);
	if ('error' in location) return location;
	if (form.label.trim() === '') return { error: 'admin.form.error.name' };
	const { kind, sheltered, active } = form;
	const capacity = form.capacity ?? undefined;
	return {
		value: { label: form.label.trim(), kind, sheltered, active, capacity, location: location.value }
	};
}

export function emptyPartner(): PartnerForm {
	return {
		label: '',
		ownerName: '',
		contact: '',
		lat: null,
		lng: null,
		capacity: null,
		feePerDay: null,
		openFrom: '',
		openTo: '',
		note: '',
		sheltered: false,
		active: true
	};
}

export function partnerForm(partner: Partner): PartnerForm {
	return {
		...emptyPartner(),
		...partner.location,
		label: partner.label,
		ownerName: partner.ownerName,
		contact: partner.contact ?? '',
		feePerDay: partner.feePerDay ?? null,
		openFrom: partner.openFrom ?? '',
		openTo: partner.openTo ?? '',
		note: partner.note ?? '',
		capacity: partner.capacity ?? null,
		sheltered: partner.sheltered,
		active: partner.active
	};
}

const optional = (text: string) => (text.trim() === '' ? undefined : text.trim());

export function toPartnerRequest(form: PartnerForm): Result<PartnerRequest> {
	const location = toLocation(form);
	if ('error' in location) return location;
	if (form.label.trim() === '' || form.ownerName.trim() === '') {
		return { error: 'admin.form.error.name' };
	}
	return {
		value: {
			label: form.label.trim(),
			ownerName: form.ownerName.trim(),
			contact: optional(form.contact),
			note: optional(form.note),
			openFrom: optional(form.openFrom),
			openTo: optional(form.openTo),
			capacity: form.capacity ?? undefined,
			feePerDay: form.feePerDay ?? undefined,
			sheltered: form.sheltered,
			active: form.active,
			location: location.value
		}
	};
}
