<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import type { MapMeta } from '#lib/features/peta/map-api.ts';
	import type { Plan, PlanStop } from '#lib/features/pedagang/vendor-api.ts';
	import type { RouteMapView } from './route-map';

	interface Props {
		readonly meta: MapMeta;
		readonly plan: Plan;
		readonly focused: PlanStop | undefined;
	}

	const { meta, plan, focused }: Props = $props();

	let container = $state<HTMLDivElement>();
	let view = $state<RouteMapView>();
	let failed = $state(false);

	$effect(() => {
		const target = container;
		if (target === undefined) return;
		const { bounds, tileStyleUrl, attributions } = meta;
		let created: RouteMapView | undefined;
		let disposed = false;
		import('./route-map')
			.then(({ createRouteMap }) => {
				if (disposed) return;
				created = createRouteMap({
					container: target,
					styleUrl: tileStyleUrl,
					bounds: [bounds.west, bounds.south, bounds.east, bounds.north],
					attributions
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
		view?.show(plan);
	});

	$effect(() => {
		if (focused) view?.focus(focused);
	});
</script>

<figure class="relative m-0 h-72 overflow-hidden rounded-2xl bg-canvas lg:h-80">
	<figcaption class="sr-only">{t('coba.route.mapLabel')}</figcaption>
	{#if failed}
		<p class="flex h-full items-center justify-center p-6 text-center text-ink-muted">
			{t('map.canvasError')}
		</p>
	{:else}
		<div bind:this={container} class="h-full w-full"></div>
	{/if}
</figure>
