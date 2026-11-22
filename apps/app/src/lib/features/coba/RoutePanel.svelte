<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { backupStops, mainStops } from '#lib/features/pedagang/timeline.ts';
	import { REPORT_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import type { PlanStop } from '#lib/features/pedagang/vendor-api.ts';
	import { fetchMeta, type MapMeta } from '#lib/features/peta/map-api.ts';
	import RouteMap from './RouteMap.svelte';
	import { useSimSession } from './sim-session.svelte';

	const session = useSimSession();

	const CONFIDENCE: Readonly<Record<PlanStop['confidence'], MessageKey>> = {
		PERKIRAAN: 'vendor.confidence.PERKIRAAN',
		DIDUKUNG_LAPORAN: 'vendor.confidence.DIDUKUNG_LAPORAN'
	};

	let meta = $state<MapMeta>();
	let focused = $state<PlanStop>();

	const main = $derived(session.plan ? mainStops(session.plan) : []);
	const backup = $derived(session.plan ? backupStops(session.plan) : []);

	onMount(() => {
		fetchMeta()
			.then((loaded) => (meta = loaded))
			.catch(() => (meta = undefined));
	});
</script>

<section aria-labelledby="route-title" class="flex flex-col gap-5">
	<div class="flex flex-col gap-1.5">
		<h2 id="route-title" class="text-title">{t('coba.route.title')}</h2>
		<p class="text-ink-muted">{t('coba.route.lead')}</p>
	</div>
	{#if session.plan === undefined}
		<p class="rounded-2xl bg-surface p-5 text-ink-muted shadow-card">{t('coba.route.waiting')}</p>
	{:else}
		{#if meta}
			<RouteMap {meta} plan={session.plan} {focused} />
		{/if}
		<ol class="flex flex-col gap-3">
			{#each main as stop (stop.id)}
				<li class="flex flex-col gap-2.5 rounded-2xl bg-surface p-4 shadow-card">
					<button
						type="button"
						onclick={() => (focused = stop)}
						class="flex items-start gap-3 text-left"
					>
						<span
							aria-hidden="true"
							class="flex size-8 flex-none items-center justify-center rounded-full bg-brand text-sm font-bold text-on-brand"
						>
							{stop.seq}
						</span>
						<span class="flex flex-1 flex-col gap-0.5">
							<span class="font-bold text-balance">{stop.label}</span>
							<span class="text-sm text-ink-muted tabular-nums">
								{t('coba.route.range', {
									start: clockLabel(stop.start),
									end: clockLabel(stop.end)
								})}
							</span>
						</span>
						{#if stop.reported}
							{@const look = REPORT_LOOK[stop.reported]}
							<span
								class="flex items-center gap-1 rounded-pill px-2.5 py-0.5 text-xs font-bold {TONE_BADGE[
									look.tone
								]}"
							>
								<Icon name={look.icon} size="sm" />{t(look.label)}
							</span>
						{/if}
					</button>
					<div class="flex flex-col gap-1 border-t border-line-soft pt-2.5">
						<h3 class="text-sm font-bold text-ink-muted">{t('coba.route.why')}</h3>
						<ul class="flex flex-col gap-1 text-[15px] leading-snug">
							{#each stop.reasons as reason (reason)}
								<li class="flex gap-2">
									<Icon name="sparkle" size="sm" class="mt-0.5 text-brand-bright" />{reason}
								</li>
							{/each}
						</ul>
						<p class="flex flex-wrap gap-1.5 pt-1">
							<span
								class="rounded-pill bg-brand-soft px-2.5 py-0.5 text-xs font-semibold text-brand"
							>
								{t(CONFIDENCE[stop.confidence])}
							</span>
							{#if stop.isTrial}
								<span
									class="rounded-pill bg-accent-soft px-2.5 py-0.5 text-xs font-semibold text-accent-text"
								>
									{t('vendor.stop.trial')}
								</span>
							{/if}
						</p>
					</div>
				</li>
			{/each}
		</ol>
		{#if backup.length > 0}
			<div class="flex flex-col gap-2 rounded-2xl bg-info-soft p-4">
				<h3 class="font-bold text-info">{t('vendor.plan.backupTitle')}</h3>
				<p class="text-sm text-ink-muted">{t('vendor.plan.backupHint')}</p>
				<ul class="flex flex-col gap-1 text-[15px]">
					{#each backup as stop (stop.id)}
						<li class="tabular-nums">
							{clockLabel(stop.start)}
							{stop.label}
						</li>
					{/each}
				</ul>
			</div>
		{/if}
	{/if}
</section>
