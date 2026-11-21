<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import type { HeatCell, MapMeta } from './map-api';
	import type { HeatMapView } from './map-view';

	interface Props {
		readonly meta: MapMeta;
		readonly cells: readonly HeatCell[];
		readonly selected: string | undefined;
		readonly label: string;
		readonly onselect: (cell: string) => void;
	}

	const { meta, cells, selected, label, onselect }: Props = $props();

	let container = $state<HTMLDivElement>();
	let view = $state<HeatMapView>();
	let failed = $state(false);

	$effect(() => {
		const target = container;
		if (target === undefined) return;
		const { bounds, tileStyleUrl, attributions } = meta;
		let created: HeatMapView | undefined;
		let disposed = false;
		import('./map-view')
			.then(({ createHeatMap }) => {
				if (disposed) return;
				created = createHeatMap({
					container: target,
					styleUrl: tileStyleUrl,
					bounds: [bounds.west, bounds.south, bounds.east, bounds.north],
					attributions,
					onSelect: (cell) => {
						onselect(cell);
					}
				});
				view = created;
			})
			.catch(() => (failed = true));
		return () => {
			disposed = true;
			created?.destroy();
		};
	});

	$effect(() => {
		view?.showCells(cells);
	});

	$effect(() => {
		view?.highlight(selected);
	});
</script>

<figure class="absolute inset-0 m-0">
	<figcaption class="sr-only">{label}</figcaption>
	{#if failed}
		<p class="flex h-full items-center justify-center p-6 text-center text-ink-muted">
			{t('map.canvasError')}
		</p>
	{:else}
		<div bind:this={container} class="h-full w-full"></div>
	{/if}
</figure>
