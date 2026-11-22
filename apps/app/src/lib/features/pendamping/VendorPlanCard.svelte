<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { backupStops, mainStops } from '#lib/features/pedagang/timeline.ts';
	import { REPORT_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import type { Plan, PlanStop } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import { statusLook } from './vendor-status';

	interface Props {
		readonly plan: Plan | undefined;
	}

	const { plan }: Props = $props();
	const running = $derived(plan?.status === 'ACTIVE' || plan?.status === 'SUPERSEDED');
	const status = $derived(statusLook(plan?.status));
	const backups = $derived(plan ? backupStops(plan) : []);
</script>

{#snippet stopRow(stop: PlanStop)}
	{@const report = stop.reported ? REPORT_LOOK[stop.reported] : undefined}
	<li class="flex items-start gap-3 border-t border-line-soft pt-3 first:border-0 first:pt-0">
		<span class="w-14 flex-none font-bold tabular-nums">{clockLabel(stop.start)}</span>
		<span class="flex flex-1 flex-col gap-0.5">
			<span class="font-bold">{stop.label}</span>
			{#if stop.reasons[0]}
				<span class="text-sm text-ink-muted">{stop.reasons[0]}</span>
			{/if}
			<span class="text-sm text-ink-muted tabular-nums">
				{t('companion.plan.range', { start: clockLabel(stop.start), end: clockLabel(stop.end) })}
			</span>
		</span>
		{#if report}
			<span
				class="flex items-center gap-1 rounded-pill px-2.5 py-1 text-sm font-bold {TONE_BADGE[
					report.tone
				]}"
			>
				<Icon name={report.icon} size="sm" />
				{t(report.label)}
			</span>
		{/if}
	</li>
{/snippet}

<DetailCard id="jadwal-pedagang" icon="calendar" title={t('companion.plan.title')}>
	{#if plan === undefined}
		<p class="text-ink-muted">{t('companion.plan.empty')}</p>
	{:else if !running}
		<p
			class="flex items-center gap-2 self-start rounded-pill px-3 py-1.5 font-bold {status.className}"
		>
			<Icon name={status.icon} size="md" />
			{t(status.label)}
		</p>
	{:else}
		<ol class="flex flex-col gap-3">
			{#each mainStops(plan) as stop (stop.id)}
				{@render stopRow(stop)}
			{/each}
		</ol>
		{#if backups.length > 0}
			<h3 class="font-bold text-ink-muted">{t('companion.plan.backup')}</h3>
			<ul class="flex flex-col gap-3">
				{#each backups as stop (stop.id)}
					{@render stopRow(stop)}
				{/each}
			</ul>
		{/if}
	{/if}
</DetailCard>
