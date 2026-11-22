import type { DayOutcome, History } from '#lib/features/pedagang/vendor-api.ts';

export interface HistoryStats {
	readonly days: number;
	readonly visitedPercent: number | undefined;
	readonly reports: number;
	readonly outcomes: Readonly<Record<DayOutcome, number>>;
}

const PERCENT = 100;
const SOLD_STATUSES = new Set(['DIDATANGI', 'DI_LUAR_JADWAL']);

export function historyStats(history: History): HistoryStats {
	const visits = history.days.flatMap((day) => day.visits);
	const visited = visits.filter((visit) => visit.status === 'DIDATANGI').length;
	const planned = visited + visits.filter((visit) => visit.status === 'TIDAK_DIDATANGI').length;
	const outcomes: Record<DayOutcome, number> = { LEBIH_LAKU: 0, SAMA: 0, KURANG_LAKU: 0 };
	for (const day of history.days) if (day.outcome) outcomes[day.outcome] += 1;
	return {
		days: history.days.filter((day) => day.visits.some((visit) => SOLD_STATUSES.has(visit.status)))
			.length,
		visitedPercent: planned === 0 ? undefined : Math.round((visited / planned) * PERCENT),
		reports: visits.filter((visit) => visit.result).length,
		outcomes
	};
}
