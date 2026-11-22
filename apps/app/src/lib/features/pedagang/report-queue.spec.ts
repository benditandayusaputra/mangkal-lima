import { describe, expect, it, vi } from 'vitest';
import { ApiError } from '#lib/api/errors.ts';
import {
	flushReports,
	queueReason,
	queueReport,
	type PendingReport,
	type QueueStore,
	type ReportSender
} from './report-queue';

function memoryStore(): QueueStore & { items: Map<string, PendingReport> } {
	const items = new Map<string, PendingReport>();
	return {
		items,
		all: () => Promise.resolve([...items.values()]),
		get: (id) => Promise.resolve(items.get(id)),
		put: (report) => {
			items.set(report.planStopId, report);
			return Promise.resolve();
		},
		remove: (id) => {
			items.delete(id);
			return Promise.resolve();
		}
	};
}

function sender(overrides: Partial<ReportSender> = {}) {
	const create = vi.fn((stopId: string) => Promise.resolve(`report-${stopId}`));
	const addReason = vi.fn(() => Promise.resolve());
	const api: ReportSender = { create, addReason, ...overrides };
	return { api, create, addReason };
}

describe('report queue', () => {
	it('EC_09 keeps one report per stop when pressed twice', async () => {
		const store = memoryStore();
		await queueReport(store, 's1', 'RAMAI');
		await queueReport(store, 's1', 'SEPI');

		expect([...store.items.values()]).toEqual([{ planStopId: 's1', value: 'RAMAI' }]);
	});

	it('sends queued reports with their reason and empties the queue', async () => {
		const store = memoryStore();
		const { api, create, addReason } = sender();
		await queueReport(store, 's1', 'SEPI');
		await queueReason(store, { planStopId: 's1', value: 'SEPI' }, 'HUJAN');

		const result = await flushReports(store, api);

		expect(create).toHaveBeenCalledExactlyOnceWith('s1', 'SEPI');
		expect(addReason).toHaveBeenCalledExactlyOnceWith('report-s1', 'HUJAN');
		expect(result).toEqual({
			sent: [expect.objectContaining({ reportId: 'report-s1' })],
			waiting: 0
		});
	});

	it('EC_25 keeps reports while offline and does not create them twice later', async () => {
		const store = memoryStore();
		const reason = vi.fn().mockRejectedValueOnce(new TypeError('Failed to fetch'));
		const { api, create } = sender({ addReason: reason });
		await queueReport(store, 's1', 'SEPI');
		await queueReason(store, { planStopId: 's1', value: 'SEPI' }, 'BANYAK_SAINGAN');

		expect((await flushReports(store, api)).waiting).toBe(1);
		reason.mockResolvedValue(undefined);
		await flushReports(store, api);

		expect(create).toHaveBeenCalledOnce();
		expect(reason).toHaveBeenLastCalledWith('report-s1', 'BANYAK_SAINGAN');
		expect(store.items.size).toBe(0);
	});

	it('drops a report the server already has', async () => {
		const store = memoryStore();
		await queueReport(store, 's1', 'BIASA');

		await flushReports(
			store,
			sender({ create: () => Promise.reject(new ApiError(409, 'CONFLICT')) }).api
		);

		expect(store.items.size).toBe(0);
	});

	it('adds a reason to a report that was already sent', async () => {
		const store = memoryStore();
		const { api, create, addReason } = sender();
		await queueReason(store, { planStopId: 's1', value: 'SEPI', reportId: 'r1' }, 'SEPI_ORANG');

		await flushReports(store, api);

		expect(create).not.toHaveBeenCalled();
		expect(addReason).toHaveBeenCalledWith('r1', 'SEPI_ORANG');
	});
});
