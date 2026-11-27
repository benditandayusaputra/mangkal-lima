<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import BigChoice from '#lib/components/lansia/BigChoice.svelte';
	import ThanksPanel from '#lib/components/lansia/ThanksPanel.svelte';
	import AskBubble from '#lib/features/pedagang/AskBubble.svelte';
	import PlanNotice from '#lib/features/pedagang/PlanNotice.svelte';
	import ReasonAsk from '#lib/features/pedagang/ReasonAsk.svelte';
	import { clockLabel, jakartaClock } from '#lib/features/pedagang/format.ts';
	import { canReport, phaseOf } from '#lib/features/pedagang/timeline.ts';
	import { REPORT_LOOK } from '#lib/features/pedagang/tones.ts';
	import type { ReportReason, ReportValue } from '#lib/features/pedagang/vendor-api.ts';
	import { useVendorSession } from '#lib/features/pedagang/vendor-session.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	const VALUES: readonly ReportValue[] = ['RAMAI', 'BIASA', 'SEPI'];
	type Step = 'ask' | 'reason' | 'thanksReport' | 'thanksReason' | 'failed';

	const session = useVendorSession();
	let step = $state<Step>('ask');
	let picked = $state<ReportValue>('RAMAI');
	let busy = $state(false);

	const target = $derived(session.timed.find((item) => item.stop.id === page.params.stopId));
	const already = $derived(target ? session.reportedValue(target.stop.id) : undefined);

	async function attempt(action: () => Promise<void>, next: Step): Promise<void> {
		busy = true;
		try {
			await action();
			step = next;
		} catch {
			step = 'failed';
		} finally {
			busy = false;
		}
	}

	function report(value: ReportValue): void {
		if (target === undefined) return;
		picked = value;
		const stopId = target.stop.id;
		void attempt(() => session.report(stopId, value), value === 'SEPI' ? 'reason' : 'thanksReport');
	}

	function giveReason(reason: ReportReason): void {
		if (target === undefined) return;
		const stopId = target.stop.id;
		void attempt(() => session.addReason(stopId, reason), 'thanksReason');
	}
</script>

<svelte:head>
	<title>{t('vendor.report.group')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-4 p-4">
	<header class="flex min-h-12 items-center justify-between font-extrabold">
		{#if step === 'reason'}
			<span>{t('vendor.reason.header')}</span>
		{:else}
			<a
				href={resolve('/(vendor)/p')}
				class="-ml-2 flex min-h-12 items-center gap-1 px-2 font-bold text-brand no-underline"
			>
				<Icon name="chevronLeft" />
				{t('vendor.report.back')}
			</a>
		{/if}
		<span class="text-lg font-normal text-ink-muted">{jakartaClock(session.now)}</span>
	</header>
	{#if step === 'thanksReport'}
		<ThanksPanel
			title={t('vendor.thanks.title')}
			body={t('vendor.thanks.report', { value: t(REPORT_LOOK[picked].label) })}
		/>
	{:else if step === 'thanksReason'}
		<ThanksPanel title={t('vendor.thanks.title')} body={t('vendor.thanks.reason')} />
	{:else if step === 'failed'}
		<PlanNotice
			icon="wifiOff"
			tone="danger"
			title={t('errors.generic')}
			onretry={() => (step = 'ask')}
			alert
		/>
	{:else if step === 'reason'}
		<ReasonAsk {busy} onpick={giveReason} />
		<a href={resolve('/(vendor)/p')} class="flex min-h-14 items-center justify-center font-bold">
			{t('vendor.reason.skip')}
		</a>
	{:else if target === undefined}
		<PlanNotice
			icon="pin"
			tone="neutral"
			title={session.load === 'loading' ? t('vendor.state.loading') : t('vendor.report.notFound')}
		/>
	{:else if already}
		<PlanNotice
			icon="check"
			tone="success"
			title={t('vendor.report.already', { value: t(REPORT_LOOK[already].label) })}
		/>
	{:else if !canReport(target, session.now)}
		<PlanNotice icon="clock" tone="info" title={t('vendor.report.notYet')} />
	{:else}
		<AskBubble
			caption={phaseOf(target, session.now) === 'done'
				? t('vendor.report.finishedAt', { time: clockLabel(target.stop.end) })
				: t('vendor.report.runningUntil', { time: clockLabel(target.stop.end) })}
			question={t('vendor.report.prompt', { place: target.stop.label })}
		/>
		<div role="group" aria-label={t('vendor.report.group')} class="flex flex-col gap-3">
			{#each VALUES as value (value)}
				{@const look = REPORT_LOOK[value]}
				<BigChoice
					icon={look.icon}
					tone={look.tone}
					title={t(look.label)}
					hint={t(`vendor.report.hint.${value}`)}
					disabled={busy}
					onclick={() => {
						report(value);
					}}
				/>
			{/each}
		</div>
		<p class="text-lg text-ink-muted">{t('vendor.report.tip')}</p>
	{/if}
</div>
