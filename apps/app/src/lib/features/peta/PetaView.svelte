<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import CellPanel from './CellPanel.svelte';
	import PetaSignInPrompt from './PetaSignInPrompt.svelte';
	import HeatControls from './HeatControls.svelte';
	import HeatLegend from './HeatLegend.svelte';
	import HeatMapCanvas from './HeatMapCanvas.svelte';
	import TopCellsTable from './TopCellsTable.svelte';
	import { formatHour } from '#lib/time/hours.ts';
	import type { DayType, ProductType } from './map-api.ts';
	import { PetaState } from './peta-state.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly locked: boolean;
		readonly prompt: boolean;
	}

	const { locked, prompt }: Props = $props();
	const peta = new PetaState();
	const hidden = 'pointer-events-none blur-md select-none';

	onMount(() => {
		void peta.init();
	});

	const canvasLabel = $derived(
		t('map.canvasLabel', {
			product: t(`product.${peta.filter.product}`),
			dayType: t(`dayType.${peta.filter.dayType}`).toLowerCase(),
			hour: formatHour(peta.filter.hour)
		})
	);

	function select(cell: string): void {
		if (locked) return;
		void peta.selectCell(cell);
	}
</script>

<div class="mx-auto grid max-w-6xl gap-4 p-3 lg:grid-cols-[minmax(0,1fr)_380px] lg:p-5">
	<div
		class="flex min-w-0 flex-col gap-3 lg:relative lg:min-h-[680px] lg:overflow-hidden lg:rounded-sheet lg:bg-line-soft"
	>
		<div
			class="relative order-2 h-[62vh] min-h-[380px] overflow-hidden rounded-sheet bg-line-soft lg:static lg:order-none lg:h-auto lg:min-h-0 lg:rounded-none"
		>
			<div class="h-full w-full {locked ? hidden : ''}" inert={locked}>
				{#if peta.meta}
					<HeatMapCanvas
						meta={peta.meta}
						cells={peta.cells}
						selected={peta.selectedCell}
						label={canvasLabel}
						onselect={select}
					/>
				{/if}
			</div>
			{#if prompt}
				<div
					class="absolute inset-0 z-10 flex items-center justify-center p-4 lg:pt-52 lg:pb-28"
				>
					<PetaSignInPrompt />
				</div>
			{/if}
		</div>
		<div
			class="order-1 flex flex-col gap-3 rounded-sheet bg-surface p-3 shadow-card lg:absolute lg:inset-x-3 lg:top-3 lg:order-none lg:shadow-raised"
		>
			<div class="flex items-center justify-between gap-2">
				<h1 class="text-lg font-extrabold tracking-tight">{t('map.title')}</h1>
				<span class="flex items-center gap-1 text-sm font-bold text-ink-muted">
					<Icon name="pin" size="sm" />{t('map.area')}
				</span>
			</div>
			{#if peta.meta}
				<HeatControls
					products={peta.meta.products}
					dayTypes={peta.meta.dayTypes}
					filter={peta.filter}
					onproduct={(product: ProductType) => {
						peta.setProduct(product);
					}}
					ondaytype={(dayType: DayType) => {
						peta.setDayType(dayType);
					}}
					onhour={(hour: number) => {
						peta.setHour(hour);
					}}
				/>
			{/if}
			<p role="status" class="text-sm text-ink-muted empty:hidden">
				{#if peta.metaStatus === 'loading' || peta.heatStatus === 'loading'}
					{t('map.loading')}
				{:else if peta.heatStatus === 'ready' && peta.cells.length === 0}
					{t('map.empty')}
				{/if}
			</p>
			{#if peta.metaStatus === 'error' || peta.heatStatus === 'error'}
				<div role="alert" class="flex items-center justify-between gap-3">
					<span>{t('errors.generic')}</span>
					<button
						type="button"
						class="min-h-11 rounded-button bg-brand px-4 font-bold text-on-brand"
						onclick={() => (peta.metaStatus === 'error' ? peta.init() : peta.loadHeat())}
					>
						{t('action.retry')}
					</button>
				</div>
			{/if}
		</div>
		<div class="absolute bottom-10 left-3 hidden lg:block">
			<HeatLegend />
		</div>
	</div>
	<div class="lg:hidden">
		<HeatLegend />
	</div>
	<aside
		class="flex flex-col gap-6 rounded-sheet bg-surface p-5 shadow-card {locked ? hidden : ''}"
		inert={locked}
		aria-hidden={locked}
	>
		<CellPanel
			explanation={peta.explanation}
			status={peta.explanationStatus}
			filter={peta.filter}
			cells={peta.cells}
			onretry={() => {
				if (peta.selectedCell !== undefined) select(peta.selectedCell);
			}}
			onclose={() => {
				peta.clearSelection();
			}}
		/>
		<TopCellsTable cells={peta.cells} selected={peta.selectedCell} onselect={select} />
	</aside>
</div>
