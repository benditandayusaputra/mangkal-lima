import { describe, expect, it } from 'vitest';
import { metricRows } from './metric-rows';

describe('metricRows', () => {
	it('labels known metrics and scales bars to the largest value', () => {
		const rows = metricRows({ M1: 0.6, M1_RANDOM: 0.3, custom: -0.15 });
		expect(rows.map((row) => row.label)).toEqual([
			'M1 hit rate 3 teratas',
			'Pembanding sel acak',
			'custom'
		]);
		expect(rows.map((row) => row.share)).toEqual([0.6, 0.3, 0.15]);
	});

	it('shows the interview count without letting it shrink the bars', () => {
		const rows = metricRows({ M1: 0.6, INTERVIEWS: 120 });
		expect(rows.map((row) => [row.share, row.count])).toEqual([
			[0.6, false],
			[0, true]
		]);
	});

	it('keeps bars relative when a value exceeds one', () => {
		expect(metricRows({ a: 2, b: 1 }).map((row) => row.share)).toEqual([1, 0.5]);
	});
});
