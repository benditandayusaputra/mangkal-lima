<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { mapsUrl } from './chat';
	import type { GeoPoint } from './sim-api';

	interface Props {
		readonly location: GeoPoint;
		readonly label: string | undefined;
	}

	const { location, label }: Props = $props();
</script>

<div class="flex flex-col">
	<svg viewBox="0 0 240 96" class="block h-24 w-full bg-canvas" aria-hidden="true">
		<rect x="8" y="8" width="54" height="30" rx="6" class="fill-line-soft" />
		<rect x="176" y="62" width="58" height="30" rx="6" class="fill-line-soft" />
		<rect x="8" y="66" width="70" height="22" rx="6" class="fill-success-soft" />
		<path d="M0 50H240M118 0V96M150 96 196 0" class="stroke-surface" stroke-width="9" />
		<path d="M66 82 112 56" class="stroke-brand-bright" stroke-width="3" stroke-dasharray="3 6" />
		<circle cx="62" cy="84" r="9" class="fill-info-soft" />
		<circle cx="62" cy="84" r="5" class="fill-info" />
		<path
			d="M120 52s-13-11-13-21a13 13 0 0 1 26 0c0 10-13 21-13 21z"
			class="fill-brand stroke-surface"
			stroke-width="2"
		/>
		<circle cx="120" cy="31" r="5" class="fill-accent" />
	</svg>
	{#if label}
		<a
			href={mapsUrl(location.lat, location.lng)}
			rel="external noopener noreferrer"
			target="_blank"
			class="flex items-center justify-between gap-2 border-b border-line-soft px-3 py-2 text-sm font-semibold text-brand"
		>
			<span class="flex items-center gap-1.5">
				<Icon name="pin" size="sm" />{label}
			</span>
			<span class="sr-only">{t('coba.maps')}</span>
			<Icon name="navigate" size="sm" />
		</a>
	{/if}
</div>
