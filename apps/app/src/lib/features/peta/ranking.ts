export interface ScoredCell {
	readonly cell: string;
	readonly score: number;
}

export const TOP_CELL_COUNT = 10;
export const MAX_SCORE = 100;
export const HEAT_BUCKETS = 6;

const PERCENT = 100;

export function topCells<T extends ScoredCell>(cells: readonly T[], count = TOP_CELL_COUNT): T[] {
	return [...cells].sort((a, b) => b.score - a.score).slice(0, count);
}

export function percentBelow(score: number, cells: readonly ScoredCell[]): number {
	if (cells.length === 0) return 0;
	const below = cells.filter((candidate) => candidate.score < score).length;
	return Math.floor((below * PERCENT) / cells.length);
}

export function heatThresholds(): number[] {
	return Array.from({ length: HEAT_BUCKETS - 1 }, (_, index) =>
		Math.round(((index + 1) * MAX_SCORE) / HEAT_BUCKETS)
	);
}

export function heatBucket(score: number): number {
	return heatThresholds().filter((threshold) => score >= threshold).length + 1;
}
