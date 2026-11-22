import type { PendingReport, QueueStore } from './report-queue';
import type { Plan } from './vendor-api';

const DB_NAME = 'mangkal';
const DB_VERSION = 1;
const REPORTS = 'reports';
const PLANS = 'plans';
const LATEST = 'latest';

export interface SavedPlan {
	readonly plan: Plan;
	readonly savedAt: number;
}

let database: Promise<IDBDatabase> | undefined;

function open(): Promise<IDBDatabase> {
	database ??= new Promise((resolve, reject) => {
		const request = indexedDB.open(DB_NAME, DB_VERSION);
		request.onupgradeneeded = () => {
			request.result.createObjectStore(REPORTS, { keyPath: 'planStopId' });
			request.result.createObjectStore(PLANS);
		};
		request.onsuccess = () => {
			resolve(request.result);
		};
		request.onerror = () => {
			reject(request.error ?? new Error('IndexedDB unavailable'));
		};
	});
	return database;
}

async function run<T>(
	storeName: string,
	mode: IDBTransactionMode,
	action: (store: IDBObjectStore) => IDBRequest
): Promise<T> {
	const db = await open();
	return new Promise((resolve, reject) => {
		const request = action(db.transaction(storeName, mode).objectStore(storeName));
		request.onsuccess = () => {
			const result: unknown = request.result;
			resolve(result as T);
		};
		request.onerror = () => {
			reject(request.error ?? new Error('IndexedDB request failed'));
		};
	});
}

export const reportStore: QueueStore = {
	all: () => run<PendingReport[]>(REPORTS, 'readonly', (store) => store.getAll()),
	get: (planStopId) =>
		run<PendingReport | undefined>(REPORTS, 'readonly', (store) => store.get(planStopId)),
	put: async (report) => {
		await run(REPORTS, 'readwrite', (store) => store.put(report));
	},
	remove: async (planStopId) => {
		await run(REPORTS, 'readwrite', (store) => store.delete(planStopId));
	}
};

export async function savePlan(plan: Plan, savedAt: number): Promise<void> {
	const saved: SavedPlan = { plan, savedAt };
	await run(PLANS, 'readwrite', (store) => store.put(saved, LATEST));
}

export function loadPlan(): Promise<SavedPlan | undefined> {
	return run<SavedPlan | undefined>(PLANS, 'readonly', (store) => store.get(LATEST));
}

export async function clearOfflineData(): Promise<void> {
	await run(REPORTS, 'readwrite', (store) => store.clear());
	await run(PLANS, 'readwrite', (store) => store.clear());
}
