<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { OUTCOME_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import type { DayOutcome, History } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import { historyStats } from './history-stats';

	interface Props {
		readonly history: History | undefined;
	}

	const { history }: Props = $props();
	const OUTCOMES: readonly DayOutcome[] = ['LEBIH_LAKU', 'SAMA', 'KURANG_LAKU'];
	const stats = $derived(history && history.days.length > 0 ? historyStats(history) : undefined);
</script>

<DetailCard id="riwayat-pedagang" icon="history" title={t('companion.history.title')}>
	{#if stats === undefined}
		<p class="text-ink-muted">{t('companion.history.empty')}</p>
	{:else}
		<dl class="grid grid-cols-3 gap-3 text-center">
			<div class="flex flex-col-reverse rounded-xl bg-canvas p-3">
				<dt class="text-sm text-ink-muted">{t('companion.history.days')}</dt>
				<dd class="text-title tabular-nums">{stats.days}</dd>
			</div>
			<div class="flex flex-col-reverse rounded-xl bg-canvas p-3">
				<dt class="text-sm text-ink-muted">{t('companion.history.visited')}</dt>
				<dd class="text-title tabular-nums">
					{`${String(stats.visitedPercent ?? 0)}%`}
				</dd>
			</div>
			<div class="flex flex-col-reverse rounded-xl bg-canvas p-3">
				<dt class="text-sm text-ink-muted">{t('companion.history.reports')}</dt>
				<dd class="text-title tabular-nums">{stats.reports}</dd>
			</div>
		</dl>
		<h3 class="font-bold">{t('companion.history.outcomes')}</h3>
		<ul class="flex flex-wrap gap-2">
			{#each OUTCOMES as outcome (outcome)}
				{@const look = OUTCOME_LOOK[outcome]}
				<li
					class="flex items-center gap-1.5 rounded-pill px-3 py-1.5 font-bold {TONE_BADGE[
						look.tone
					]}"
				>
					<Icon name={look.icon} size="sm" />
					{t(look.label)}
					<span class="tabular-nums">{stats.outcomes[outcome]}</span>
				</li>
			{/each}
		</ul>
	{/if}
</DetailCard>
