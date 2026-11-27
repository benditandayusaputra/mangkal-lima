<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { mainStops } from '#lib/features/pedagang/timeline.ts';
	import { REPORT_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import type { Plan, PlanStop } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import type { PreviewLoad } from './vendor-detail.svelte';
	import { statusLook } from './vendor-status';

	interface Props {
		readonly plan: Plan | undefined;
		readonly tomorrow: Plan | undefined;
		readonly tomorrowLoad: PreviewLoad;
		readonly onshowtomorrow: () => void;
	}

	const { plan, tomorrow, tomorrowLoad, onshowtomorrow }: Props = $props();
	let showTomorrow = $state(false);

	const tab =
		'flex min-h-11 flex-1 items-center justify-center rounded-button font-bold aria-pressed:bg-brand aria-pressed:text-on-brand';
</script>

{#snippet planBody(shown: Plan)}
	{@const running = shown.status === 'ACTIVE' || shown.status === 'SUPERSEDED'}
	{@const status = statusLook(shown.status)}
	{@const backup = shown.backupFirstStop ?? undefined}
	{#if !running}
		<p
			class="flex items-center gap-2 self-start rounded-pill px-3 py-1.5 font-bold {status.className}"
		>
			<Icon name={status.icon} size="md" />
			{t(status.label)}
		</p>
	{:else}
		<ol class="flex flex-col gap-3">
			{#each mainStops(shown) as stop (stop.id)}
				{@render stopRow(stop)}
			{/each}
		</ol>
		{#if backup}
			<h3 class="font-bold text-ink-muted">{t('companion.plan.backup')}</h3>
			<p>{t('vendor.plan.backupFirst', { place: backup.label })}</p>
		{/if}
	{/if}
{/snippet}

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

<DetailCard
	id="jadwal-pedagang"
	icon="calendar"
	title={showTomorrow ? t('companion.plan.tomorrowTitle') : t('companion.plan.title')}
>
	<div
		role="group"
		aria-label={t('companion.plan.pick')}
		class="flex gap-1.5 rounded-button bg-canvas p-1"
	>
		<button
			type="button"
			class={tab}
			aria-pressed={!showTomorrow}
			onclick={() => (showTomorrow = false)}
		>
			{t('companion.plan.today')}
		</button>
		<button
			type="button"
			class={tab}
			aria-pressed={showTomorrow}
			onclick={() => {
				showTomorrow = true;
				onshowtomorrow();
			}}
		>
			{t('companion.plan.tomorrow')}
		</button>
	</div>
	{#if !showTomorrow}
		{#if plan === undefined}
			<p class="text-ink-muted">{t('companion.plan.empty')}</p>
		{:else}
			{@render planBody(plan)}
		{/if}
	{:else if tomorrowLoad === 'loading' || tomorrowLoad === 'idle'}
		<p role="status" class="text-ink-muted">{t('companion.plan.tomorrowLoading')}</p>
	{:else if tomorrowLoad === 'none'}
		<p class="text-ink-muted">{t('companion.plan.tomorrowOff')}</p>
	{:else if tomorrowLoad === 'error' || tomorrow === undefined}
		<p role="alert" class="font-bold text-danger">{t('errors.generic')}</p>
		<button
			type="button"
			class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line font-bold"
			onclick={onshowtomorrow}
		>
			<Icon name="refresh" />
			{t('action.retry')}
		</button>
	{:else}
		<p class="rounded-xl bg-canvas p-3 text-sm text-ink-muted">{t('companion.plan.estimate')}</p>
		{@render planBody(tomorrow)}
	{/if}
</DetailCard>
