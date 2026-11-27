<script lang="ts">
	import { onMount } from 'svelte';
	import DayOutcomeCard from '#lib/features/pedagang/DayOutcomeCard.svelte';
	import HistoryDayCard from '#lib/features/pedagang/HistoryDayCard.svelte';
	import PlanNotice from '#lib/features/pedagang/PlanNotice.svelte';
	import VisitHere from '#lib/features/pedagang/VisitHere.svelte';
	import { HistoryState } from '#lib/features/pedagang/history-state.svelte.ts';
	import type { DayOutcome } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';

	const history = new HistoryState();

	onMount(() => {
		void history.refresh();
	});
</script>

<svelte:head>
	<title>{t('vendor.history.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-4 p-4">
	<div>
		<h1 class="text-[32px] leading-tight font-extrabold tracking-tight">
			{t('vendor.history.title')}
		</h1>
		<p class="text-ink-muted">{t('vendor.history.subtitle')}</p>
	</div>
	{#if history.load === 'loading'}
		<p class="sr-only" role="status">{t('vendor.state.loading')}</p>
		<div aria-hidden="true" class="h-64 animate-pulse rounded-3xl bg-surface shadow-card"></div>
	{:else if history.load === 'error'}
		<PlanNotice
			icon="wifiOff"
			tone="danger"
			title={t('errors.generic')}
			onretry={() => void history.refresh()}
			alert
		/>
	{:else}
		{#if !history.todayAnswered || history.outcome === 'saved'}
			<DayOutcomeCard
				status={history.outcome}
				onanswer={(outcome: DayOutcome) => void history.answerToday(outcome)}
			/>
		{/if}
		<VisitHere status={history.visit} onconfirm={() => void history.visitHere()} />
		{#each history.days as day (day.date)}
			<HistoryDayCard {day} />
		{:else}
			<PlanNotice icon="history" tone="neutral" title={t('vendor.history.empty')} />
		{/each}
	{/if}
</div>
