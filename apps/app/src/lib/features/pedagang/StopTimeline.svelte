<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { clockLabel } from './format';
	import { canReport, phaseOf, type TimedStop } from './timeline';
	import { REPORT_LOOK, TONE_BADGE } from './tones';
	import type { ReportValue } from './vendor-api';

	interface Props {
		readonly label: string;
		readonly stops: readonly TimedStop[];
		readonly now: number;
		readonly reportedValue: (stopId: string) => ReportValue | undefined;
		readonly reportable: boolean;
	}

	const { label, stops, now, reportedValue, reportable }: Props = $props();
</script>

<ol aria-label={label} class="flex flex-col gap-3">
	{#each stops as item, index (item.stop.id)}
		{@const phase = reportable ? phaseOf(item, now) : 'upcoming'}
		{@const reported = reportedValue(item.stop.id)}
		<li class="flex gap-3">
			<span
				aria-hidden="true"
				class="mt-4 flex size-9 flex-none items-center justify-center rounded-full text-[15px] font-extrabold {phase ===
				'done'
					? 'bg-brand-bright text-on-brand'
					: phase === 'now'
						? 'bg-brand text-on-brand'
						: 'bg-surface text-ink-subtle shadow-card'}"
			>
				{#if phase === 'done'}<Icon name="check" size="sm" />{:else}{index + 1}{/if}
			</span>
			<div class="flex flex-1 flex-col gap-1.5 rounded-[20px] bg-surface p-4 shadow-card">
				<p class="flex items-baseline gap-2">
					<span class="text-2xl font-extrabold tabular-nums">{clockLabel(item.stop.start)}</span>
					<span class="text-[17px] text-ink-muted">
						{t('vendor.stop.until', { time: clockLabel(item.stop.end) })}
					</span>
				</p>
				<span class="text-[21px] font-bold first-letter:uppercase">{item.stop.label}</span>
				{#if item.stop.reasons[0]}
					<span class="text-lg text-ink-subtle first-letter:uppercase">
						{item.stop.reasons[0]}.
					</span>
				{/if}
				<div class="flex flex-wrap gap-2">
					{#if phase === 'now'}
						<span class="rounded-pill bg-brand px-3 py-0.5 text-base font-bold text-on-brand">
							{t('vendor.stop.now')}
						</span>
					{:else if phase === 'done'}
						<span class="sr-only">{t('vendor.stop.done')}</span>
					{/if}
					{#if reported}
						<span
							class="flex items-center gap-1 rounded-pill px-3 py-0.5 text-base font-bold {TONE_BADGE[
								REPORT_LOOK[reported].tone
							]}"
						>
							<Icon name={REPORT_LOOK[reported].icon} size="sm" />{t(REPORT_LOOK[reported].label)}
						</span>
					{/if}
					{#if item.stop.isTrial}
						<span
							class="flex items-center gap-1 rounded-pill bg-accent-soft px-3 py-0.5 text-base font-bold text-accent-text"
						>
							<Icon name="sparkle" size="sm" />{t('vendor.stop.trial')}
						</span>
					{/if}
				</div>
				{#if reportable && !reported && canReport(item, now)}
					<a
						href={resolve('/(vendor)/p/lapor/[stopId]', { stopId: item.stop.id })}
						class="flex min-h-12 items-center font-bold"
					>
						{t('vendor.report.action')}
					</a>
				{/if}
			</div>
		</li>
	{/each}
</ol>
