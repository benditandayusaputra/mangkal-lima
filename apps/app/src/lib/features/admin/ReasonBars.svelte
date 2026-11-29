<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { REASON_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import { t } from '#lib/i18n/messages.ts';
	import type { components } from '../../api/schema';
	import AdminCard from './AdminCard.svelte';

	interface Props {
		readonly reasons: readonly components['schemas']['ReasonCount'][];
	}

	const { reasons }: Props = $props();
	const PERCENT = 100;
	const sorted = $derived([...reasons].sort((a, b) => b.count - a.count));
	const largest = $derived(Math.max(1, ...reasons.map((reason) => reason.count)));
</script>

<AdminCard
	icon="down"
	id="alasan-sepi"
	title={t('admin.analysis.reasons')}
	lead={t('admin.analysis.reasonsNote')}
>
	{#if sorted.length === 0}
		<p class="text-ink-muted">{t('admin.analysis.noData')}</p>
	{:else}
		<ul class="flex flex-col gap-3">
			{#each sorted as item (item.reason)}
				{@const look = REASON_LOOK[item.reason]}
				<li class="grid grid-cols-[minmax(0,13rem)_1fr_2.5rem] items-center gap-3 text-sm">
					<span class="flex items-center gap-2 font-bold">
						<span
							class="flex size-7 flex-none items-center justify-center rounded-lg {TONE_BADGE[
								look.tone
							]}"
						>
							<Icon name={look.icon} size="sm" />
						</span>
						{t(look.label)}
					</span>
					<span class="h-3 rounded-pill bg-canvas" aria-hidden="true">
						<span
							class="block h-full rounded-pill bg-brand"
							style:width="{(item.count / largest) * PERCENT}%"
						></span>
					</span>
					<span class="text-right font-bold tabular-nums">{item.count}</span>
				</li>
			{/each}
		</ul>
	{/if}
</AdminCard>
