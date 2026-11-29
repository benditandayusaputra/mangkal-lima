<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { messageOr, t } from '#lib/i18n/messages.ts';
	import { formatHour } from '#lib/time/hours.ts';
	import type { CellExplanation, HeatCell, HeatFilter } from './map-api';
	import type { LoadStatus } from './peta-state.svelte';
	import { percentBelow } from './ranking';

	interface Props {
		readonly explanation: CellExplanation | undefined;
		readonly status: LoadStatus;
		readonly filter: HeatFilter;
		readonly cells: readonly HeatCell[];
		readonly onretry: () => void;
		readonly onclose: () => void;
	}

	const { explanation, status, filter, cells, onretry, onclose }: Props = $props();

	const PERCENT = 100;

	const area = $derived(cells.find((cell) => cell.cell === explanation?.cell)?.kelurahan);

	const largest = $derived(
		Math.max(1, ...(explanation?.components ?? []).map((part) => Math.abs(part.value)))
	);

	function barWidth(value: number): string {
		return `${String((Math.abs(value) / largest) * PERCENT)}%`;
	}

	const number = new Intl.NumberFormat('id-ID', {
		maximumFractionDigits: 2,
		signDisplay: 'exceptZero'
	});
</script>

<section aria-labelledby="sel-judul" aria-busy={status === 'loading'} class="flex flex-col gap-4">
	<div class="flex items-start justify-between gap-3">
		<h2 id="sel-judul" class="text-xl font-extrabold tracking-tight">{t('map.cell.title')}</h2>
		{#if status !== 'idle'}
			<button
				type="button"
				class="flex size-11 items-center justify-center rounded-xl bg-canvas"
				aria-label={t('map.cell.close')}
				onclick={onclose}
			>
				<Icon name="close" />
			</button>
		{/if}
	</div>
	{#if status === 'idle'}
		<p class="text-ink-muted">{t('map.cell.prompt')}</p>
	{:else if status === 'loading'}
		<p class="sr-only">{t('map.cell.loading')}</p>
		<div aria-hidden="true" class="h-16 animate-pulse rounded-card bg-canvas"></div>
		<div aria-hidden="true" class="h-24 animate-pulse rounded-card bg-canvas"></div>
	{:else if status === 'error' || explanation === undefined}
		<p>{t('errors.generic')}</p>
		<button type="button" class="self-start font-bold text-brand underline" onclick={onretry}>
			{t('action.retry')}
		</button>
	{:else}
		<div class="flex items-center gap-4">
			<span
				class="flex size-16 flex-none flex-col items-center justify-center rounded-card bg-heat-6 text-white"
			>
				<span class="text-2xl leading-none font-extrabold">{explanation.score}</span>
				<span class="text-xs font-bold">{t('map.cell.score')}</span>
			</span>
			<div class="flex flex-col gap-1.5">
				{#if area}
					<p class="font-extrabold">{t('map.cell.area', { area })}</p>
				{/if}
				<p class="text-sm text-ink-muted">
					{t('map.cell.context', {
						product: t(`product.${filter.product}`),
						dayType: t(`dayType.${filter.dayType}`).toLowerCase(),
						hour: formatHour(filter.hour),
						percent: percentBelow(explanation.score, cells)
					})}
				</p>
				<span
					class="self-start rounded-pill px-3 py-1 text-xs font-bold {explanation.confidence ===
					'DIDUKUNG_LAPORAN'
						? 'bg-success-soft text-success'
						: 'bg-info-soft text-info'}"
				>
					{t(`confidence.${explanation.confidence}`)}
				</span>
			</div>
		</div>
		{#if explanation.reasons.length > 0}
			<h3 class="text-sm font-bold">{t('map.cell.reasons')}</h3>
			<ul class="-mt-2 list-disc pl-5">
				{#each explanation.reasons as reason (reason)}
					<li>{reason}</li>
				{/each}
			</ul>
		{/if}
		{#if explanation.components.length > 0}
			<h3 class="text-sm font-bold">{t('map.cell.components')}</h3>
			<ul class="-mt-2 flex flex-col gap-3">
				{#each explanation.components as part (part.name)}
					<li class="flex flex-col gap-1.5">
						<span class="flex justify-between text-sm font-semibold">
							<span>{messageOr(`map.component.${part.name}`, part.name)}</span>
							<strong class={part.value < 0 ? 'text-danger' : 'text-info'}>
								{number.format(part.value)}
							</strong>
						</span>
						<span aria-hidden="true" class="flex h-1.5 rounded-pill bg-line-soft">
							<span
								class="rounded-pill {part.value < 0 ? 'bg-danger' : 'bg-info'}"
								style:width={barWidth(part.value)}
							></span>
						</span>
					</li>
				{/each}
			</ul>
		{/if}
	{/if}
</section>
