import type { HistoryDay, ReportValue } from './vendor-api';

export type ReportCounts = Readonly<Record<ReportValue, number>>;

export function countReports(days: readonly HistoryDay[]): ReportCounts {
	const counts: Record<ReportValue, number> = { RAMAI: 0, BIASA: 0, SEPI: 0 };
	for (const visit of days.flatMap((day) => day.visits)) {
		if (visit.result) counts[visit.result] += 1;
	}
	return counts;
}
