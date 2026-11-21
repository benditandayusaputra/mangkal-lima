import { describe, expect, it } from 'vitest';
import { heatBucket, heatThresholds, percentBelow, topCells } from './ranking';

const cells = [
	{ cell: 'a', score: 10 },
	{ cell: 'b', score: 90 },
	{ cell: 'c', score: 50 },
	{ cell: 'd', score: 70 }
];

describe('topCells', () => {
	it('returns the highest scores first, limited to the count', () => {
		expect(topCells(cells, 2).map((c) => c.cell)).toEqual(['b', 'd']);
	});

	it('does not mutate the input', () => {
		topCells(cells);
		expect(cells[0]?.cell).toBe('a');
	});
});

describe('percentBelow', () => {
	it('is the share of cells with a lower score', () => {
		expect(percentBelow(70, cells)).toBe(50);
	});

	it('never claims the top cell beats every cell', () => {
		const many = Array.from({ length: 315 }, (_, index) => ({ cell: String(index), score: index }));
		expect(percentBelow(314, many)).toBe(99);
	});

	it('is zero without cells', () => {
		expect(percentBelow(70, [])).toBe(0);
	});
});

describe('heat buckets', () => {
	it('splits 0 to 100 into six steps', () => {
		expect(heatThresholds()).toEqual([17, 33, 50, 67, 83]);
	});

	it('maps scores to buckets 1 to 6', () => {
		expect(heatBucket(0)).toBe(1);
		expect(heatBucket(50)).toBe(4);
		expect(heatBucket(100)).toBe(6);
	});
});
