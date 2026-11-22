import { describe, expect, it } from 'vitest';
import { metricRows } from './metric-rows';

describe('metricRows', () => {
	it('labels known metrics and scales bars to the largest value', () => {
		const rows = metricRows({ m1_hit_rate_top3: 0.6, m1_random_baseline: 0.3, custom: -0.15 });
		expect(rows.map((row) => row.label)).toEqual([
			'M1 hit rate 3 teratas',
			'Pembanding sel acak',
			'custom'
		]);
		expect(rows.map((row) => row.share)).toEqual([0.6, 0.3, 0.15]);
	});

	it('keeps bars relative when a value exceeds one', () => {
		expect(metricRows({ a: 2, b: 1 }).map((row) => row.share)).toEqual([1, 0.5]);
	});
});
