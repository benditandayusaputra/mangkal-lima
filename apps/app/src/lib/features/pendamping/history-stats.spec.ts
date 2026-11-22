import { describe, expect, it } from 'vitest';
import historyExample from '../../../../../../docs/api/examples/me-history.json' with { type: 'json' };
import type { History } from '#lib/features/pedagang/vendor-api.ts';
import { historyStats } from './history-stats';

describe('historyStats', () => {
	it('summarises days, visits, reports and outcomes', () => {
		const history: History = {
			days: [
				{
					date: '2026-11-24',
					outcome: 'LEBIH_LAKU',
					visits: [
						{ label: 'A', status: 'DIDATANGI', result: 'RAMAI' },
						{ label: 'B', status: 'TIDAK_DIDATANGI' },
						{ label: 'C', status: 'TIDAK_DIKETAHUI' }
					]
				},
				{ date: '2026-11-23', visits: [{ label: 'D', status: 'DI_LUAR_JADWAL' }] },
				{ date: '2026-11-22', visits: [{ label: 'E', status: 'TIDAK_DIDATANGI' }] }
			]
		};
		expect(historyStats(history)).toEqual({
			days: 2,
			visitedPercent: 33,
			reports: 1,
			outcomes: { LEBIH_LAKU: 1, SAMA: 0, KURANG_LAKU: 0 }
		});
	});

	it('leaves the percentage empty without planned visits', () => {
		expect(historyStats({ days: [] }).visitedPercent).toBeUndefined();
	});

	it('reads the API example', () => {
		expect(historyStats(historyExample.body as History).days).toBeGreaterThan(0);
	});
});
