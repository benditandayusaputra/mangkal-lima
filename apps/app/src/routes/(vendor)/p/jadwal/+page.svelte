<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import AudioButton from '#lib/features/pedagang/AudioButton.svelte';
	import OfflineNotice from '#lib/features/pedagang/OfflineNotice.svelte';
	import PlanState from '#lib/features/pedagang/PlanState.svelte';
	import StopTimeline from '#lib/features/pedagang/StopTimeline.svelte';
	import { clockLabel, dayLabel } from '#lib/features/pedagang/format.ts';
	import { mapsUrl } from '#lib/features/coba/chat.ts';
	import { doneCount } from '#lib/features/pedagang/timeline.ts';
	import { useVendorSession } from '#lib/features/pedagang/vendor-session.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	const PERCENT = 100;
	const session = useVendorSession();

	const total = $derived(session.timed.length);
	const done = $derived(doneCount(session.timed, session.now));
	const lastEnd = $derived(session.timed.at(-1)?.stop.end);
	const backup = $derived(session.plan?.backupFirstStop ?? undefined);
	const reportedValue = (stopId: string) => session.reportedValue(stopId);
</script>

<svelte:head>
	<title>{t('vendor.home.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-4 p-4">
	<div>
		<h1 class="text-[32px] leading-tight font-extrabold tracking-tight">
			{t('vendor.home.title')}
		</h1>
		{#if session.plan}
			<p class="text-ink-muted">{dayLabel(session.plan.date, true)}</p>
		{/if}
	</div>
	{#if session.load === 'offline'}
		<OfflineNotice savedAt={session.savedAt} />
	{/if}
	<PlanState
		load={session.load}
		status={session.plan?.status}
		onretry={() => void session.refresh()}
	/>
	{#if session.plan && total > 0}
		<div class="flex flex-col gap-3 rounded-[22px] bg-brand p-5 text-on-brand">
			<p class="flex items-baseline justify-between gap-2">
				<span class="font-bold">{t('vendor.plan.progress', { done, total })}</span>
				{#if lastEnd}
					<span class="text-[17px] text-on-brand-muted">
						{t('vendor.stop.until', { time: clockLabel(lastEnd) })}
					</span>
				{/if}
			</p>
			<span aria-hidden="true" class="flex h-2.5 overflow-hidden rounded-pill bg-brand-strong">
				<span class="rounded-pill bg-accent" style:width="{(done / total) * PERCENT}%"></span>
			</span>
			{#if session.plan.audioAvailable}
				<AudioButton variant="accent" />
			{/if}
		</div>
		<StopTimeline
			label={t('vendor.plan.list')}
			stops={session.timed}
			now={session.now}
			{reportedValue}
			reportable
		/>
		<p class="flex items-start gap-2 text-[17px] text-ink-subtle">
			<Icon name="shield" class="mt-1" />{t('vendor.plan.note')}
		</p>
		{#if backup}
			<section
				aria-labelledby="rute-cadangan"
				class="flex flex-col gap-3 rounded-[22px] bg-surface p-5 shadow-card"
			>
				<div>
					<h2 id="rute-cadangan" class="text-[23px] font-extrabold">
						{t('vendor.plan.backupTitle')}
					</h2>
					<p class="text-lg text-ink-muted">{t('vendor.plan.backupHint')}</p>
				</div>
				<p class="text-xl font-bold">{t('vendor.plan.backupFirst', { place: backup.label })}</p>
				<a
					href={mapsUrl(backup.lat, backup.lng)}
					target="_blank"
					rel="external noopener noreferrer"
					class="flex min-h-14 items-center justify-center gap-2 rounded-button border-2 border-brand px-5 text-xl font-bold text-brand no-underline"
				>
					<Icon name="pin" size="md" />{t('vendor.plan.backupOpen')}
				</a>
			</section>
		{/if}
	{/if}
</div>
