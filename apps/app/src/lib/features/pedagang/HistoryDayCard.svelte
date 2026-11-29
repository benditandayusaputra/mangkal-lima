<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { clockLabel, dayLabel } from './format';
	import {
		OUTCOME_LOOK,
		REASON_LOOK,
		REPORT_LOOK,
		TONE_BADGE,
		TONE_TEXT,
		type Look
	} from './tones';
	import type { HistoryDay, HistoryVisit } from './vendor-api';

	interface Props {
		readonly day: HistoryDay;
		readonly open?: boolean;
	}

	const { day, open = false }: Props = $props();

	const UNREPORTED: Look = { icon: 'dots', tone: 'neutral', label: 'visit.TIDAK_DIKETAHUI' };

	function lookOf(visit: HistoryVisit): Look {
		if (visit.result) return REPORT_LOOK[visit.result];
		if (visit.status === 'TIDAK_DIDATANGI')
			return { icon: 'close', tone: 'neutral', label: 'visit.TIDAK_DIDATANGI' };
		return UNREPORTED;
	}

	function timeOf(visit: HistoryVisit): string {
		if (!visit.start) return '';
		const start = clockLabel(visit.start);
		return visit.end
			? t('vendor.settings.workRange', { start, end: clockLabel(visit.end) })
			: start;
	}
</script>

<details {open} class="group rounded-3xl bg-surface shadow-card">
	<summary
		class="flex min-h-18 cursor-pointer list-none flex-wrap items-center gap-x-3 gap-y-1 rounded-3xl p-5 hover:bg-brand-soft/50 [&::-webkit-details-marker]:hidden"
	>
		<span class="flex flex-1 flex-col">
			<span class="text-[23px] font-extrabold">{dayLabel(day.date)}</span>
			<span class="text-ink-muted">
				{t('vendor.history.dayStops', { count: day.visits.length })}
			</span>
		</span>
		{#if day.outcome}
			{@const look = OUTCOME_LOOK[day.outcome]}
			<span
				class="flex items-center gap-1 rounded-pill px-3 py-0.5 text-base font-bold {TONE_BADGE[
					look.tone
				]}"
			>
				<Icon name={look.icon} size="sm" />{t('vendor.history.outcome', { outcome: t(look.label) })}
			</span>
		{/if}
		<span
			aria-hidden="true"
			class="flex size-10 items-center justify-center rounded-full bg-canvas text-brand transition-transform group-open:rotate-90"
		>
			<Icon name="chevronRight" />
		</span>
	</summary>
	<ul class="flex flex-col gap-4 border-t border-line-soft p-5">
		{#each day.visits as visit, index (`${visit.planStopId ?? 'luar'}-${String(index)}`)}
			{@const look = lookOf(visit)}
			<li class="flex gap-3">
				<span
					aria-hidden="true"
					class="flex size-11 flex-none items-center justify-center rounded-xl {TONE_BADGE[
						look.tone
					]}"
				>
					<Icon name={look.icon} />
				</span>
				<div class="flex flex-col gap-0.5">
					<span class="flex flex-wrap gap-x-3 text-[17px]">
						<span class="text-ink-muted">{timeOf(visit)}</span>
						<strong class={TONE_TEXT[look.tone]}>{t(look.label)}</strong>
					</span>
					<span class="font-bold first-letter:uppercase">{visit.label}</span>
					{#if visit.reason}
						<span class="text-[17px] text-ink-muted">
							{t('vendor.history.reason', { reason: t(REASON_LOOK[visit.reason].label) })}
						</span>
					{/if}
					{#if visit.status === 'DI_LUAR_JADWAL'}
						<span
							class="self-start rounded-pill bg-accent-soft px-2.5 py-0.5 text-[15px] font-bold text-accent-text"
						>
							{t('visit.DI_LUAR_JADWAL')}
						</span>
					{/if}
				</div>
			</li>
		{/each}
	</ul>
</details>
