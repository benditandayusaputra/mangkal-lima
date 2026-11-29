<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AudioButton from './AudioButton.svelte';
	import StopHeading from './StopHeading.svelte';
	import type { StopPhase } from './timeline';
	import type { PlanStop } from './vendor-api';

	interface Props {
		readonly stop: PlanStop;
		readonly phase: StopPhase;
		readonly position: number;
		readonly total: number;
		readonly audioAvailable: boolean;
	}

	const { stop, phase, position, total, audioAvailable }: Props = $props();
	const proven = $derived(stop.confidence === 'DIDUKUNG_LAPORAN');
</script>

<section
	aria-labelledby="titik-sekarang"
	class="-mt-8 flex flex-col gap-4 rounded-sheet bg-surface p-5 shadow-raised"
>
	<div class="flex items-center justify-between gap-2">
		<span
			class="flex items-center gap-2 rounded-pill bg-brand-soft px-3 py-1 text-lg font-bold text-brand"
		>
			<span aria-hidden="true" class="size-2.5 rounded-full bg-brand-bright"></span>
			{phase === 'now' ? t('vendor.stop.now') : t('vendor.stop.next')}
		</span>
		<span class="text-lg text-ink-muted">{t('vendor.stop.position', { n: position, total })}</span>
	</div>
	<StopHeading {stop} large id="titik-sekarang" />
	{#if stop.reasons[0]}
		<p class="flex items-center gap-3">
			<span
				aria-hidden="true"
				class="flex size-11 flex-none items-center justify-center rounded-xl bg-info-soft text-info"
			>
				<Icon name="users" />
			</span>
			<span class="first-letter:uppercase">{stop.reasons[0]}.</span>
		</p>
	{/if}
	<div class="flex flex-wrap gap-2">
		<span
			class="flex items-center gap-1.5 rounded-pill px-3 py-1 text-lg font-bold {proven
				? 'bg-success-soft text-success'
				: 'bg-canvas text-ink-subtle'}"
		>
			<Icon name={proven ? 'check' : 'sparkle'} size="sm" />{t(
				`vendor.confidence.${stop.confidence}`
			)}
		</span>
		{#if stop.isTrial}
			<span
				class="flex items-center gap-1.5 rounded-pill bg-accent-soft px-3 py-1 text-lg font-bold text-accent-text"
			>
				<Icon name="sparkle" size="sm" />{t('vendor.stop.trial')}
			</span>
		{/if}
	</div>
	<div class="flex flex-col gap-3">
		<a
			href={stop.mapsUrl}
			target="_blank"
			rel="external noopener noreferrer"
			class="flex min-h-15.5 items-center justify-center gap-2.5 rounded-button bg-brand text-[21px] font-bold text-on-brand no-underline hover:text-on-brand"
		>
			<Icon name="navigate" />{t('vendor.stop.openMaps')}
		</a>
		{#if audioAvailable}
			<AudioButton />
		{/if}
	</div>
</section>
