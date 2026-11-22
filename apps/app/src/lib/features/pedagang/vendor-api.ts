import { api } from '#lib/api/client.ts';
import type { components } from '../../api/schema';

type Schemas = components['schemas'];

export type Plan = Schemas['PlanView'];
export type PlanStop = Schemas['PlanStopView'];
export type ReportValue = Schemas['ReportValue'];
export type ReportReason = Schemas['ReportReason'];
export type DayOutcome = Schemas['DayOutcome'];
export type VendorSettings = Schemas['VendorSettings'];
export type SettingsUpdate = Schemas['VendorSettingsUpdate'];
export type History = Schemas['HistoryView'];
export type HistoryDay = Schemas['HistoryDay'];
export type HistoryVisit = Schemas['HistoryVisit'];
export type GeoPoint = Schemas['GeoPoint'];
export type SessionUser = Schemas['SessionUser'];
export type ProductType = Schemas['ProductType'];
export type VehicleType = Schemas['VehicleType'];
export type WorkDay = VendorSettings['workDays'][number];

export const HISTORY_DAYS = 14;

export const PRODUCTS: readonly ProductType[] = [
	'KOPI',
	'MINUMAN',
	'JAJANAN',
	'MAKANAN_BERAT',
	'BUAH',
	'LAINNYA'
];
export const VEHICLES: readonly VehicleType[] = ['GEROBAK', 'SEPEDA', 'MOTOR'];

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

export async function fetchSessionUser(): Promise<SessionUser> {
	return present((await api.GET('/api/v1/auth/me')).data);
}

export async function fetchPlan(): Promise<Plan> {
	return present((await api.GET('/api/v1/me/plan')).data);
}

export async function fetchAudioUrl(): Promise<string> {
	return present((await api.GET('/api/v1/me/plan/audio')).data).url;
}

export async function createReport(planStopId: string, value: ReportValue): Promise<string> {
	const { data } = await api.POST('/api/v1/me/reports', { body: { planStopId, value } });
	return present(data).id;
}

export async function addReportReason(reportId: string, reason: ReportReason): Promise<void> {
	await api.PATCH('/api/v1/me/reports/{id}', {
		params: { path: { id: reportId } },
		body: { reason }
	});
}

export async function takeDayOff(): Promise<Plan> {
	return present((await api.POST('/api/v1/me/day-off')).data);
}

export async function markSoldOut(): Promise<Plan> {
	return present((await api.POST('/api/v1/me/sold-out')).data);
}

export async function fetchSettings(): Promise<VendorSettings> {
	return present((await api.GET('/api/v1/me/settings')).data);
}

export async function updateSettings(update: SettingsUpdate): Promise<VendorSettings> {
	return present((await api.PATCH('/api/v1/me/settings', { body: update })).data);
}

export async function revokeConsent(): Promise<void> {
	await api.DELETE('/api/v1/me');
}

export async function fetchHistory(): Promise<History> {
	const query = { days: HISTORY_DAYS };
	return present((await api.GET('/api/v1/me/history', { params: { query } })).data);
}

export async function recordVisit(location: GeoPoint): Promise<void> {
	await api.POST('/api/v1/me/visits', { body: { location } });
}

export async function recordDayOutcome(date: string, outcome: DayOutcome): Promise<void> {
	await api.PUT('/api/v1/me/days/{date}/outcome', {
		params: { path: { date } },
		body: { outcome }
	});
}
