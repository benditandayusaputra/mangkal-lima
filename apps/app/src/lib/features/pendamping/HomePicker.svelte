<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { currentPosition } from '#lib/features/pedagang/geolocation.ts';
	import type { GeoPoint } from '#lib/features/pedagang/vendor-api.ts';
	import { fetchMeta, type MapMeta } from '#lib/features/peta/map-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import type { HomeMapView } from './home-map';
	import { isInside, warnOutsideServiceArea } from './service-area';

	interface Props {
		readonly error?: string;
		value: GeoPoint | undefined;
	}

	let { value = $bindable(), ...rest }: Props = $props();

	let meta = $state<MapMeta>();
	let container = $state<HTMLDivElement>();
	let view = $state<HomeMapView>();
	let mapFailed = $state(false);
	let locating = $state<'idle' | 'busy' | 'failed'>('idle');

	onMount(() => {
		fetchMeta()
			.then((loaded) => (meta = loaded))
			.catch(() => (mapFailed = true));
	});

	$effect(() => {
		const target = container;
		if (target === undefined || meta === undefined) return;
		const { bounds, tileStyleUrl, attributions } = meta;
		let created: HomeMapView | undefined;
		let disposed = false;
		import('./home-map')
			.then(({ createHomeMap }) => {
				if (disposed) return;
				created = createHomeMap({
					container: target,
					styleUrl: tileStyleUrl,
					bounds: [bounds.west, bounds.south, bounds.east, bounds.north],
					attributions,
					onpick: accept
				});
				view = created;
				if (value) created.show(value);
			})
			.catch(() => (mapFailed = true));
		return () => {
			disposed = true;
			created?.destroy();
		};
	});

	function accept(point: GeoPoint): void {
		if (meta && !isInside(point, meta.bounds)) {
			value = undefined;
			warnOutsideServiceArea();
			return;
		}
		value = point;
	}

	async function useHere(): Promise<void> {
		locating = 'busy';
		try {
			const point = await currentPosition();
			accept(point);
			if (value) view?.show(point);
			locating = 'idle';
		} catch {
			locating = 'failed';
		}
	}
</script>

<div class="flex flex-col gap-3">
	<p id="rumah-hint" class="text-ink-muted">{t('companion.form.homeHint')}</p>
	{#if !mapFailed}
		<figure class="relative m-0 h-64 overflow-hidden rounded-2xl bg-canvas">
			<figcaption class="sr-only">{t('companion.form.mapLabel')}</figcaption>
			<div bind:this={container} class="h-full w-full"></div>
			<span
				aria-hidden="true"
				class="pointer-events-none absolute top-1/2 left-1/2 flex -translate-x-1/2 -translate-y-full text-brand drop-shadow"
			>
				<Icon name="pin" size="lg" />
			</span>
		</figure>
	{/if}
	<button
		type="button"
		class="flex min-h-12 items-center justify-center gap-2 rounded-button bg-brand-soft px-4 font-bold text-brand"
		aria-describedby="rumah-hint"
		disabled={locating === 'busy'}
		onclick={() => void useHere()}
	>
		<Icon name="locate" />
		{locating === 'busy' ? t('companion.form.homeLocating') : t('companion.form.homeHere')}
	</button>
	<div aria-live="polite">
		{#if locating === 'failed'}
			<p class="font-bold text-danger">{t('companion.form.homeFailed')}</p>
		{:else if value}
			<p class="flex items-center gap-2 font-bold text-success">
				<Icon name="check" size="md" />
				{t('companion.form.homeSet')}
			</p>
		{/if}
	</div>
	{#if rest.error && !value}
		<p class="text-sm font-bold text-danger">{rest.error}</p>
	{/if}
</div>
