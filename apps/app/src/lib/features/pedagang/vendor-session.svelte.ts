import { getContext, setContext } from 'svelte';
import { ApiError } from '#lib/api/errors.ts';
import { loadPlan, reportStore, savePlan } from './offline-store';
import { flushReports, queueReason, queueReport, type PendingReport } from './report-queue';
import { timeStops } from './timeline';
import {
	addReportReason,
	createReport,
	fetchPlan,
	fetchSessionUser,
	markSoldOut,
	takeDayOff,
	type Plan,
	type ReportReason,
	type ReportValue
} from './vendor-api';

export type PlanLoad = 'loading' | 'ready' | 'offline' | 'noPlan' | 'expired' | 'error';

const CONTEXT_KEY = Symbol('vendor-session');
const sender = { create: createReport, addReason: addReportReason };

function loadFromError(error: unknown): PlanLoad | undefined {
	if (!(error instanceof ApiError)) return undefined;
	if (error.code === 'NOT_FOUND') return 'noPlan';
	if (error.code === 'UNAUTHENTICATED') return 'expired';
	return 'error';
}

export class VendorSession {
	plan = $state<Plan>();
	load = $state<PlanLoad>('loading');
	savedAt = $state<number>();
	now = $state(Date.now());
	pending = $state<readonly PendingReport[]>([]);
	displayName = $state<string>();
	timed = $derived(this.plan ? timeStops(this.plan) : []);

	async refresh(): Promise<void> {
		let plan: Plan;
		try {
			plan = await fetchPlan();
		} catch (error) {
			const load = loadFromError(error);
			if (load !== undefined) this.load = load;
			else await this.#useSavedPlan();
			return;
		}
		this.#usePlan(plan, 'ready');
		this.savedAt = this.now;
		await savePlan(plan, this.now);
	}

	async loadUser(): Promise<void> {
		try {
			this.displayName = (await fetchSessionUser()).displayName;
		} catch {
			this.displayName = undefined;
		}
	}

	reportedValue(stopId: string): ReportValue | undefined {
		const queued = this.pending.find((item) => item.planStopId === stopId);
		return (
			queued?.value ?? this.plan?.stops.find((stop) => stop.id === stopId)?.reported ?? undefined
		);
	}

	isQueued(stopId: string): boolean {
		return this.pending.some((item) => item.planStopId === stopId);
	}

	async report(stopId: string, value: ReportValue): Promise<void> {
		await queueReport(reportStore, stopId, value);
		this.#markReported(stopId, value, undefined);
		await this.flush();
	}

	async addReason(stopId: string, reason: ReportReason): Promise<void> {
		const reportId = this.plan?.stops.find((stop) => stop.id === stopId)?.reportId ?? undefined;
		await queueReason(reportStore, { planStopId: stopId, value: 'SEPI', reportId }, reason);
		await this.flush();
	}

	async flush(): Promise<void> {
		try {
			const result = await flushReports(reportStore, sender);
			for (const sent of result.sent)
				this.#markReported(sent.planStopId, sent.value, sent.reportId);
		} finally {
			this.pending = await reportStore.all();
		}
	}

	async dayOff(): Promise<void> {
		this.#usePlan(await takeDayOff(), 'ready');
	}

	async soldOut(): Promise<void> {
		this.#usePlan(await markSoldOut(), 'ready');
	}

	tick(): void {
		this.now = Date.now();
	}

	#usePlan(plan: Plan, load: PlanLoad): void {
		this.plan = plan;
		this.load = load;
	}

	async #useSavedPlan(): Promise<void> {
		const saved = await loadPlan();
		if (saved === undefined) {
			this.load = 'error';
			return;
		}
		this.#usePlan(saved.plan, 'offline');
		this.savedAt = saved.savedAt;
	}

	#markReported(stopId: string, value: ReportValue, reportId: string | undefined): void {
		if (this.plan === undefined) return;
		const stops = this.plan.stops.map((stop) =>
			stop.id === stopId ? { ...stop, reported: value, reportId: reportId ?? stop.reportId } : stop
		);
		this.plan = { ...this.plan, stops };
	}
}

export function provideVendorSession(session: VendorSession): void {
	setContext(CONTEXT_KEY, session);
}

export function useVendorSession(): VendorSession {
	return getContext<VendorSession>(CONTEXT_KEY);
}
