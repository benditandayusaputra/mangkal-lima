import { jakartaDate } from '#lib/features/pedagang/format.ts';
import {
	createAnalysisAction,
	fetchAnalysis,
	listAnalysisActions,
	listAnalysisReports,
	revokeAnalysisAction,
	runAnalysis,
	type Analysis,
	type AnalysisActionType,
	type CalibrationBucket,
	type MissedStop,
	type ProductType
} from './admin-api';
import { PagedList, type PagedLoad } from './paged.svelte';
import { shiftWeek, weekOf, type Week } from './week';

export interface CalibrationRow {
	readonly decile: number;
	readonly meanScore: number;
	readonly reports: number;
	readonly ramai: number;
	readonly biasa: number;
	readonly sepi: number;
}

export function calibrationRows(buckets: readonly CalibrationBucket[]): CalibrationRow[] {
	return [...buckets]
		.sort((a, b) => b.decile - a.decile)
		.map((bucket) => ({
			decile: bucket.decile,
			meanScore: bucket.meanScore,
			reports: bucket.reports,
			ramai: bucket.ramaiShare,
			sepi: bucket.sepiShare,
			biasa: Math.max(0, 1 - bucket.ramaiShare - bucket.sepiShare)
		}));
}

export class AnalysisState {
	week = $state<Week>(weekOf(jakartaDate(Date.now())));
	area = $state('');
	product = $state<ProductType | ''>('');
	analysis = $state<Analysis>();
	load = $state<PagedLoad>('loading');
	acted = $state<Readonly<Record<string, AnalysisActionType>>>({});
	snapshot = $state<'idle' | 'busy' | 'done' | 'failed'>('idle');
	readonly actions = new PagedList(listAnalysisActions);
	readonly reports = new PagedList(listAnalysisReports);

	async refresh(): Promise<void> {
		this.load = 'loading';
		try {
			this.analysis = await fetchAnalysis({
				...this.week,
				product: this.product === '' ? undefined : this.product,
				area: this.area.trim() === '' ? undefined : this.area.trim()
			});
			this.load = 'ready';
		} catch {
			this.load = 'error';
		}
	}

	async moveWeek(weeks: number): Promise<void> {
		this.week = shiftWeek(this.week, weeks);
		await this.refresh();
	}

	async act(stop: MissedStop, action: AnalysisActionType): Promise<void> {
		const product = this.product === '' ? undefined : this.product;
		await createAnalysisAction(stop, action, product);
		this.acted = { ...this.acted, [stop.stopPointId]: action };
		await this.actions.refresh();
	}

	async revoke(id: string): Promise<void> {
		await revokeAnalysisAction(id);
		await this.actions.refresh();
	}

	async makeSnapshot(): Promise<void> {
		this.snapshot = 'busy';
		try {
			await runAnalysis(this.week.from, this.week.to);
			this.snapshot = 'done';
			await this.reports.refresh();
		} catch {
			this.snapshot = 'failed';
		}
	}

	labelOf(stopPointId: string): string {
		return (
			this.analysis?.missedStops.find((stop) => stop.stopPointId === stopPointId)?.label ??
			stopPointId
		);
	}
}
