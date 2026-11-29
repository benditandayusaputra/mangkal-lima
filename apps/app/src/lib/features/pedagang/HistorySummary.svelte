<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { ReportCounts } from './history-counts';
	import { REPORT_LOOK, TONE_BADGE } from './tones';
	import type { ReportValue } from './vendor-api';

	interface Props {
		readonly counts: ReportCounts;
	}

	const { counts }: Props = $props();
	const VALUES: readonly ReportValue[] = ['RAMAI', 'BIASA', 'SEPI'];
</script>

<section aria-labelledby="ringkasan-riwayat" class="flex flex-col gap-3">
	<h2 id="ringkasan-riwayat" class="text-[23px] font-extrabold">
		{t('vendor.history.summaryTitle')}
	</h2>
	<ul class="grid grid-cols-3 gap-3">
		{#each VALUES as value (value)}
			{@const look = REPORT_LOOK[value]}
			<li class="flex flex-col items-center gap-1.5 rounded-3xl bg-surface p-4 shadow-card">
				<span
					aria-hidden="true"
					class="flex size-12 items-center justify-center rounded-2xl {TONE_BADGE[look.tone]}"
				>
					<Icon name={look.icon} size="lg" />
				</span>
				<span class="text-[32px] leading-none font-extrabold tabular-nums">{counts[value]}</span>
				<span class="font-bold">{t(look.label)}</span>
			</li>
		{/each}
	</ul>
	<p class="text-ink-muted">{t('vendor.history.summaryHint')}</p>
</section>
