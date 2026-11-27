import { api } from '#lib/api/client.ts';
import type { components } from '../../api/schema';

type Schemas = components['schemas'];

export type VendorSummary = Schemas['VendorSummary'];
export type VendorDetail = Schemas['VendorDetail'];
export type VendorRegistration = Schemas['VendorRegistrationRequest'];
export type VendorUpdate = Schemas['VendorUpdateRequest'];
export type LoginLink = Schemas['LoginLinkView'];
export type AgeGroup = Schemas['AgeGroup'];
export type PlanStatus = Schemas['PlanStatus'];

export const VENDOR_PAGE_SIZE = 100;
export const HISTORY_DAYS = 30;

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

function byId(id: string) {
	return { params: { path: { id } } };
}

export async function listVendors(): Promise<VendorSummary[]> {
	const query = { page: 0, size: VENDOR_PAGE_SIZE };
	const { data } = await api.GET('/api/v1/companion/vendors', { params: { query } });
	return present(data).items;
}

export async function registerVendor(body: VendorRegistration): Promise<VendorDetail> {
	return present((await api.POST('/api/v1/companion/vendors', { body })).data);
}

export async function fetchVendor(id: string): Promise<VendorDetail> {
	return present((await api.GET('/api/v1/companion/vendors/{id}', byId(id))).data);
}

export async function updateVendor(id: string, body: VendorUpdate): Promise<VendorDetail> {
	const { data } = await api.PATCH('/api/v1/companion/vendors/{id}', { ...byId(id), body });
	return present(data);
}

export async function fetchVendorPlan(id: string) {
	return present((await api.GET('/api/v1/companion/vendors/{id}/plan', byId(id))).data);
}

export async function fetchVendorPlanPreview(id: string) {
	return present((await api.GET('/api/v1/companion/vendors/{id}/plan/preview', byId(id))).data);
}

export async function fetchVendorHistory(id: string) {
	const { data } = await api.GET('/api/v1/companion/vendors/{id}/history', {
		params: { path: { id }, query: { days: HISTORY_DAYS } }
	});
	return present(data);
}

export async function createLoginLink(id: string): Promise<LoginLink> {
	return present((await api.POST('/api/v1/companion/vendors/{id}/login-link', byId(id))).data);
}

export async function revokeVendorPasskeys(id: string): Promise<void> {
	await api.DELETE('/api/v1/companion/vendors/{id}/passkeys', byId(id));
}

export async function revokeVendorConsent(id: string): Promise<void> {
	await api.DELETE('/api/v1/companion/vendors/{id}', byId(id));
}
