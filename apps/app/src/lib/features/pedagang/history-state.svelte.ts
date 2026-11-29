import { feedback } from '#lib/components/feedback.svelte.ts';
import { t } from '#lib/i18n/messages.ts';
import { jakartaDate } from './format';
import { countReports } from './history-counts';
import { currentPosition } from './geolocation';
import {
	fetchHistory,
	recordDayOutcome,
	recordVisit,
	type DayOutcome,
	type HistoryDay
} from './vendor-api';

export type HistoryLoad = 'loading' | 'ready' | 'error';
export type ActionState = 'idle' | 'busy' | 'saved' | 'failed';

export class HistoryState {
	days = $state<readonly HistoryDay[]>([]);
	load = $state<HistoryLoad>('loading');
	outcome = $state<ActionState>('idle');
	visit = $state<ActionState>('idle');
	readonly today = jakartaDate(Date.now());

	todayOutcome = $derived(this.days.find((day) => day.date === this.today)?.outcome);
	reportCounts = $derived(countReports(this.days));

	async refresh(): Promise<void> {
		this.load = 'loading';
		try {
			this.days = (await fetchHistory()).days;
			this.load = 'ready';
		} catch {
			this.load = 'error';
		}
	}

	async answerToday(outcome: DayOutcome): Promise<void> {
		this.outcome = 'busy';
		try {
			await recordDayOutcome(this.today, outcome);
			this.days = this.days.map((day) => (day.date === this.today ? { ...day, outcome } : day));
			this.outcome = 'saved';
			feedback.show({ title: t('vendor.history.outcomeSaved') });
		} catch {
			this.outcome = 'failed';
		}
	}

	async visitHere(): Promise<void> {
		this.visit = 'busy';
		try {
			await recordVisit(await currentPosition());
			this.visit = 'saved';
			feedback.show({ title: t('vendor.history.visitSaved'), icon: 'pin' });
			await this.refresh();
		} catch {
			this.visit = 'failed';
		}
	}
}
