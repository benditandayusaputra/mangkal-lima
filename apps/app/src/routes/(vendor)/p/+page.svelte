<script lang="ts">
	import { resolve } from '$app/paths';
	import CurrentStopCard from '#lib/features/pedagang/CurrentStopCard.svelte';
	import DayOffSheet from '#lib/features/pedagang/DayOffSheet.svelte';
	import OfflineNotice from '#lib/features/pedagang/OfflineNotice.svelte';
	import PlanNotice from '#lib/features/pedagang/PlanNotice.svelte';
	import PlanState from '#lib/features/pedagang/PlanState.svelte';
	import QueuedReports from '#lib/features/pedagang/QueuedReports.svelte';
	import StopLinkCard from '#lib/features/pedagang/StopLinkCard.svelte';
	import TodayHeader from '#lib/features/pedagang/TodayHeader.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { focusStop, nextAfter, phaseOf, stopToReport } from '#lib/features/pedagang/timeline.ts';
	import { useVendorSession } from '#lib/features/pedagang/vendor-session.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	const session = useVendorSession();

	const active = $derived(session.plan?.status === 'ACTIVE');
	const focus = $derived(focusStop(session.timed, session.now));
	const next = $derived(focus ? nextAfter(session.timed, focus) : undefined);
	const toReport = $derived(
		stopToReport(session.timed, session.now, (id) => session.reportedValue(id) !== undefined)
	);
	const showPlan = $derived(session.load === 'ready' || session.load === 'offline');
</script>

<svelte:head>
	<title>{t('vendor.nav.today')} | {t('app.name')}</title>
</svelte:head>

<TodayHeader
	now={session.now}
	displayName={session.displayName}
	offline={session.load === 'offline'}
/>

<div class="flex flex-col gap-4 px-4">
	<PlanState
		load={session.load}
		status={session.plan?.status}
		onretry={() => void session.refresh()}
	/>
	{#if showPlan && session.plan}
		{#if active && focus}
			<CurrentStopCard
				stop={focus.stop}
				phase={phaseOf(focus, session.now)}
				position={session.timed.indexOf(focus) + 1}
				total={session.timed.length}
				audioAvailable={session.plan.audioAvailable}
			/>
		{:else if active}
			<PlanNotice
				icon="check"
				tone="success"
				title={t('vendor.state.finishedTitle')}
				body={t('vendor.state.finishedBody')}
			/>
		{/if}
		{#if session.load === 'offline'}
			<OfflineNotice savedAt={session.savedAt} />
		{/if}
		{#if session.plan.changeReason && active}
			<p role="status" class="rounded-[20px] bg-info-soft p-4 text-info">
				{t('vendor.changed', { reason: session.plan.changeReason })}
			</p>
		{/if}
		{#if toReport}
			<StopLinkCard
				href={resolve('/(vendor)/p/lapor/[stopId]', { stopId: toReport.stop.id })}
				icon="chat"
				tone="accent"
				caption={t('vendor.report.finishedAt', { time: clockLabel(toReport.stop.end) })}
				title={t('vendor.report.prompt', { place: toReport.stop.label })}
			/>
		{/if}
		<QueuedReports pending={session.pending} />
		{#if active && next}
			<StopLinkCard
				href={resolve('/(vendor)/p/jadwal')}
				icon="pin"
				tone="accent"
				caption={t('vendor.stop.nextLink', { time: clockLabel(next.stop.start) })}
				title={next.stop.label}
			/>
		{/if}
		<DayOffSheet
			available={active && session.load === 'ready'}
			ondayoff={() => session.dayOff()}
			onsoldout={() => session.soldOut()}
		/>
	{/if}
</div>
