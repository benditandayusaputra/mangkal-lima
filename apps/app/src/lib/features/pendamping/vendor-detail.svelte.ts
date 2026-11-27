import { ApiError } from '#lib/api/errors.ts';
import type { History, Plan } from '#lib/features/pedagang/vendor-api.ts';
import {
	createLoginLink,
	fetchVendor,
	fetchVendorHistory,
	fetchVendorPlan,
	fetchVendorPlanPreview,
	revokeVendorConsent,
	revokeVendorPasskeys,
	type LoginLink,
	type VendorDetail
} from './companion-api';

export type DetailLoad = 'loading' | 'ready' | 'notFound' | 'error';
export type ActionState = 'idle' | 'busy' | 'done' | 'failed';
export type PreviewLoad = 'idle' | 'loading' | 'ready' | 'none' | 'error';

async function optional<T>(request: Promise<T>): Promise<T | undefined> {
	try {
		return await request;
	} catch (error) {
		if (error instanceof ApiError && error.code === 'NOT_FOUND') return undefined;
		throw error;
	}
}

export class VendorDetailState {
	vendor = $state<VendorDetail>();
	plan = $state<Plan>();
	history = $state<History>();
	tomorrow = $state<Plan>();
	tomorrowLoad = $state<PreviewLoad>('idle');
	load = $state<DetailLoad>('loading');
	link = $state<LoginLink>();
	linkState = $state<ActionState>('idle');
	revokeState = $state<ActionState>('idle');
	consentState = $state<ActionState>('idle');

	readonly #id: string;

	constructor(id: string) {
		this.#id = id;
	}

	async refresh(): Promise<void> {
		this.load = 'loading';
		try {
			const [vendor, plan, history] = await Promise.all([
				fetchVendor(this.#id),
				optional(fetchVendorPlan(this.#id)),
				optional(fetchVendorHistory(this.#id))
			]);
			this.vendor = vendor;
			this.plan = plan;
			this.history = history;
			this.load = 'ready';
		} catch (error) {
			this.load = error instanceof ApiError && error.code === 'NOT_FOUND' ? 'notFound' : 'error';
		}
	}

	async loadTomorrow(): Promise<void> {
		if (this.tomorrowLoad !== 'idle' && this.tomorrowLoad !== 'error') return;
		this.tomorrowLoad = 'loading';
		try {
			this.tomorrow = await optional(fetchVendorPlanPreview(this.#id));
			this.tomorrowLoad = this.tomorrow ? 'ready' : 'none';
		} catch {
			this.tomorrowLoad = 'error';
		}
	}

	async sendLink(): Promise<void> {
		this.linkState = 'busy';
		try {
			this.link = await createLoginLink(this.#id);
			this.linkState = 'done';
		} catch {
			this.linkState = 'failed';
		}
	}

	async revoke(): Promise<void> {
		this.revokeState = 'busy';
		try {
			await revokeVendorPasskeys(this.#id);
			if (this.vendor) this.vendor = { ...this.vendor, hasPasskey: false };
			this.revokeState = 'done';
		} catch {
			this.revokeState = 'failed';
		}
	}

	async withdrawConsent(): Promise<boolean> {
		this.consentState = 'busy';
		try {
			await revokeVendorConsent(this.#id);
			this.consentState = 'done';
			return true;
		} catch {
			this.consentState = 'failed';
			return false;
		}
	}
}
