import { ApiError } from '#lib/api/errors.ts';
import type { ReportReason, ReportValue } from './vendor-api';

export interface PendingReport {
	readonly planStopId: string;
	readonly value: ReportValue;
	readonly reportId?: string;
	readonly reason?: ReportReason;
}

export interface QueueStore {
	all(): Promise<PendingReport[]>;
	get(planStopId: string): Promise<PendingReport | undefined>;
	put(report: PendingReport): Promise<void>;
	remove(planStopId: string): Promise<void>;
}

export interface ReportSender {
	create(planStopId: string, value: ReportValue): Promise<string>;
	addReason(reportId: string, reason: ReportReason): Promise<void>;
}

export interface FlushResult {
	readonly sent: readonly PendingReport[];
	readonly waiting: number;
}

const FINAL_CODES = new Set(['CONFLICT', 'REASON_WINDOW_CLOSED', 'NOT_FOUND', 'VALIDATION_FAILED']);

function isFinal(error: unknown): boolean {
	return error instanceof ApiError && FINAL_CODES.has(error.code);
}

async function sendOne(
	store: QueueStore,
	sender: ReportSender,
	item: PendingReport
): Promise<PendingReport> {
	let current = item;
	if (current.reportId === undefined) {
		current = { ...current, reportId: await sender.create(current.planStopId, current.value) };
		await store.put(current);
	}
	if (current.reason !== undefined && current.reportId !== undefined) {
		await sender.addReason(current.reportId, current.reason);
	}
	await store.remove(current.planStopId);
	return current;
}

export async function flushReports(store: QueueStore, sender: ReportSender): Promise<FlushResult> {
	const sent: PendingReport[] = [];
	for (const item of await store.all()) {
		try {
			sent.push(await sendOne(store, sender, item));
		} catch (error) {
			if (!isFinal(error)) break;
			await store.remove(item.planStopId);
		}
	}
	return { sent, waiting: (await store.all()).length };
}

export async function queueReport(
	store: QueueStore,
	planStopId: string,
	value: ReportValue
): Promise<void> {
	if ((await store.get(planStopId)) !== undefined) return;
	await store.put({ planStopId, value });
}

export async function queueReason(
	store: QueueStore,
	report: PendingReport,
	reason: ReportReason
): Promise<void> {
	const pending = await store.get(report.planStopId);
	await store.put({ ...(pending ?? report), reason });
}
