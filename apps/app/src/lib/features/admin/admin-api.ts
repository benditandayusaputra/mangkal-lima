import { api } from '#lib/api/client.ts';
import type { components } from '../../api/schema';

type Schemas = components['schemas'];

export type AdminMetrics = Schemas['AdminMetrics'];
export type JobStatus = Schemas['JobStatusView'];
export type StopPoint = Schemas['StopPointView'];
export type StopPointRequest = Schemas['StopPointRequest'];
export type StopPointKind = Schemas['StopPointKind'];
export type Partner = Schemas['PartnerView'];
export type PartnerRequest = Schemas['PartnerRequest'];
export type AdminEvent = Schemas['EventView'];
export type EventRequest = Schemas['EventRequest'];
export type ModerationItem = Schemas['ModerationItem'];
export type ReplanRequest = Schemas['ReplanRequest'];
export type ReplanScope = Schemas['ReplanScope'];
export type ImportResult = Schemas['ImportResult'];
export type EvalRun = Schemas['EvalRunView'];
export type Analysis = Schemas['AnalysisView'];
export type CalibrationBucket = Schemas['CalibrationBucket'];
export type MissedStop = Schemas['MissedStop'];
export type AnalysisAction = Schemas['AnalysisActionView'];
export type AnalysisActionType = Schemas['AnalysisActionType'];
export type AnalysisReport = Schemas['AnalysisReportView'];
export type ProductType = Schemas['ProductType'];
export type AdminJob = Schemas['AdminJob'];
export type AdminUser = Schemas['AdminUserView'];
export type AdminUserRequest = Schemas['AdminUserRequest'];
export type AdminUserUpdate = Schemas['AdminUserUpdateRequest'];

export interface Page<Item> {
	readonly items: Item[];
	readonly total: number;
}

export interface PageQuery {
	readonly page: number;
	readonly size: number;
}

export interface AnalysisFilter {
	readonly from: string;
	readonly to: string;
	readonly product?: ProductType;
	readonly area?: string;
}

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

const byId = (id: string) => ({ params: { path: { id } } });
const paged = (query: PageQuery) => ({ params: { query } });

export async function fetchMetrics(): Promise<AdminMetrics> {
	return present((await api.GET('/api/v1/admin/metrics')).data);
}

export async function resolveMapsLink(url: string): Promise<Schemas['GeoPoint']> {
	return present((await api.POST('/api/v1/admin/maps-links/resolve', { body: { url } })).data);
}

export async function replan(body: ReplanRequest): Promise<number> {
	return present((await api.POST('/api/v1/admin/replan', { body })).data).queued;
}

export async function listStopPoints(query: PageQuery): Promise<Page<StopPoint>> {
	return present((await api.GET('/api/v1/admin/stop-points', paged(query))).data);
}

export async function saveStopPoint(body: StopPointRequest, id?: string): Promise<StopPoint> {
	const { data } = id
		? await api.PUT('/api/v1/admin/stop-points/{id}', { ...byId(id), body })
		: await api.POST('/api/v1/admin/stop-points', { body });
	return present(data);
}

export async function deleteStopPoint(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/stop-points/{id}', byId(id));
}

export async function listPartners(query: PageQuery): Promise<Page<Partner>> {
	return present((await api.GET('/api/v1/admin/partners', paged(query))).data);
}

export async function savePartner(body: PartnerRequest, id?: string): Promise<Partner> {
	const { data } = id
		? await api.PUT('/api/v1/admin/partners/{id}', { ...byId(id), body })
		: await api.POST('/api/v1/admin/partners', { body });
	return present(data);
}

export async function deletePartner(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/partners/{id}', byId(id));
}

export async function listEvents(query: PageQuery): Promise<Page<AdminEvent>> {
	return present((await api.GET('/api/v1/admin/events', paged(query))).data);
}

export async function saveEvent(body: EventRequest, id?: string): Promise<AdminEvent> {
	const { data } = id
		? await api.PUT('/api/v1/admin/events/{id}', { ...byId(id), body })
		: await api.POST('/api/v1/admin/events', { body });
	return present(data);
}

export async function deleteEvent(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/events/{id}', byId(id));
}

export async function listModeration(query: PageQuery): Promise<Page<ModerationItem>> {
	return present((await api.GET('/api/v1/admin/moderation', paged(query))).data);
}

export async function decideModeration(id: string, approve: boolean): Promise<void> {
	if (approve) await api.POST('/api/v1/admin/moderation/{id}/approve', byId(id));
	else await api.POST('/api/v1/admin/moderation/{id}/reject', byId(id));
}

export async function importInterviews(file: File): Promise<ImportResult> {
	const form = new FormData();
	form.append('file', file);
	const { data } = await api.POST('/api/v1/admin/evaluation/interviews', {
		body: { file: '' },
		bodySerializer: () => form
	});
	return present(data);
}

export async function runEvaluation(): Promise<EvalRun> {
	return present((await api.POST('/api/v1/admin/evaluation/run')).data);
}

export async function fetchAnalysis(filter: AnalysisFilter): Promise<Analysis> {
	const { data } = await api.GET('/api/v1/admin/analysis', { params: { query: filter } });
	return present(data);
}

export async function listAnalysisActions(query: PageQuery): Promise<Page<AnalysisAction>> {
	return present((await api.GET('/api/v1/admin/analysis/actions', paged(query))).data);
}

export async function createAnalysisAction(
	stop: MissedStop,
	action: AnalysisActionType,
	product: ProductType | undefined
): Promise<AnalysisAction> {
	const body = { stopPointId: stop.stopPointId, action, product };
	return present((await api.POST('/api/v1/admin/analysis/actions', { body })).data);
}

export async function revokeAnalysisAction(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/analysis/actions/{id}', byId(id));
}

export async function listAnalysisReports(query: PageQuery): Promise<Page<AnalysisReport>> {
	return present((await api.GET('/api/v1/admin/analysis/reports', paged(query))).data);
}

export async function runAnalysis(from: string, to: string): Promise<AnalysisReport> {
	return present((await api.POST('/api/v1/admin/analysis/run', { body: { from, to } })).data);
}

export function analysisCsvUrl(id: string): string {
	return `/api/v1/admin/analysis/reports/${encodeURIComponent(id)}.csv`;
}

export async function runJob(job: AdminJob): Promise<JobStatus> {
	const { data } = await api.POST('/api/v1/admin/jobs/{job}', { params: { path: { job } } });
	return present(data);
}

export async function listAdminUsers(query: PageQuery): Promise<Page<AdminUser>> {
	return present((await api.GET('/api/v1/admin/users', paged(query))).data);
}

export async function createAdminUser(body: AdminUserRequest): Promise<AdminUser> {
	return present((await api.POST('/api/v1/admin/users', { body })).data);
}

export async function updateAdminUser(id: string, body: AdminUserUpdate): Promise<AdminUser> {
	return present((await api.PATCH('/api/v1/admin/users/{id}', { ...byId(id), body })).data);
}

export async function deleteAdminUser(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/users/{id}', byId(id));
}

export async function resetAdminPasskeys(id: string): Promise<void> {
	await api.DELETE('/api/v1/admin/users/{id}/passkeys', byId(id));
}
