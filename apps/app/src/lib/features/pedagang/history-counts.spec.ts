import { describe, expect, it } from 'vitest';
import history from '../../../../../../docs/api/examples/me-history.json' with { type: 'json' };
import { countReports } from './history-counts';
import type { HistoryDay } from './vendor-api';

describe('countReports', () => {
	it('counts every reported stop by result', () => {
		const counts = countReports(history.body.days as HistoryDay[]);
		expect(counts.RAMAI + counts.BIASA + counts.SEPI).toBeGreaterThan(0);
		expect(counts.SEPI).toBeGreaterThanOrEqual(1);
	});

	it('returns zeros without history', () => {
		expect(countReports([])).toEqual({ RAMAI: 0, BIASA: 0, SEPI: 0 });
	});
});
