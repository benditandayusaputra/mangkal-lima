<script lang="ts">
	import { onMount } from 'svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import AnalysisFilters from '#lib/features/admin/AnalysisFilters.svelte';
	import AnalysisFollowUp from '#lib/features/admin/AnalysisFollowUp.svelte';
	import AnalysisSnapshots from '#lib/features/admin/AnalysisSnapshots.svelte';
	import CalibrationChart from '#lib/features/admin/CalibrationChart.svelte';
	import LoadBlock from '#lib/features/admin/LoadBlock.svelte';
	import MissedStops from '#lib/features/admin/MissedStops.svelte';
	import ReasonBars from '#lib/features/admin/ReasonBars.svelte';
	import StatCard from '#lib/features/admin/StatCard.svelte';
	import { AnalysisState, calibrationRows } from '#lib/features/admin/analysis-state.svelte.ts';
	import type { AnalysisActionType, MissedStop } from '#lib/features/admin/admin-api.ts';
	import { percent } from '#lib/features/admin/format.ts';
	import { t } from '#lib/i18n/messages.ts';

	const board = new AnalysisState();

	onMount(() => {
		void board.refresh();
		void board.actions.refresh();
		void board.reports.refresh();
	});

	const optionalPercent = (value: number | null | undefined) =>
		value === undefined || value === null ? t('admin.metrics.none') : percent(value);
</script>

<svelte:head>
	<title>{t('admin.analysis.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.analysis.title')} lead={t('admin.analysis.lead')} />

<AnalysisFilters {board} />

<LoadBlock load={board.load} empty={false} onretry={() => void board.refresh()}>
	{#if board.analysis}
		{@const { summary } = board.analysis}
		<div class="grid grid-cols-2 gap-3 xl:grid-cols-4">
			<StatCard
				icon="pin"
				label={t('admin.analysis.visitRate')}
				value={percent(summary.m14 ?? summary.visitRate)}
				hint={t('admin.analysis.visitRateHint')}
			/>
			<StatCard
				icon="clipboard"
				label={t('admin.analysis.reports')}
				value={String(summary.reportsCounted)}
				hint={t('admin.analysis.reportsHint')}
			/>
			<StatCard
				icon="up"
				label={t('admin.analysis.m13')}
				value={optionalPercent(summary.m13)}
				hint={t('admin.analysis.m13Hint')}
			/>
			<StatCard
				icon="sparkle"
				label={t('admin.analysis.m15')}
				value={optionalPercent(summary.m15)}
				hint={t('admin.analysis.m15Hint')}
			/>
		</div>
		<CalibrationChart rows={calibrationRows(board.analysis.calibration)} />
		<MissedStops
			stops={board.analysis.missedStops}
			acted={board.acted}
			onact={(stop: MissedStop, action: AnalysisActionType) => board.act(stop, action)}
		/>
		<ReasonBars reasons={board.analysis.reasons} />
	{/if}
</LoadBlock>

<AnalysisFollowUp {board} />
<AnalysisSnapshots {board} />
