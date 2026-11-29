<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { resolveMapsLink } from './admin-api';
	import { isShortMapsLink, pointFromMapsLink } from './maps-link';

	interface Props {
		readonly id: string;
		lat: number | null;
		lng: number | null;
	}

	let { lat = $bindable(), lng = $bindable(), ...rest }: Props = $props();

	let link = $state('');
	let linkState = $state<'idle' | 'read' | 'resolving' | 'short' | 'unknown'>('idle');

	async function resolveShort(text: string): Promise<void> {
		linkState = 'resolving';
		try {
			const point = await resolveMapsLink(text);
			if (link.trim() !== text) return;
			lat = point.lat;
			lng = point.lng;
			linkState = 'read';
		} catch {
			if (link.trim() === text) linkState = 'short';
		}
	}

	function readLink(): void {
		const text = link.trim();
		if (text === '') {
			linkState = 'idle';
			return;
		}
		const point = pointFromMapsLink(text);
		if (point) {
			lat = point.lat;
			lng = point.lng;
			linkState = 'read';
			return;
		}
		if (isShortMapsLink(text)) void resolveShort(text);
		else linkState = 'unknown';
	}

	const field =
		'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink tabular-nums';
	const MESSAGES = {
		idle: 'admin.form.mapsLinkHint',
		read: 'admin.form.mapsLinkRead',
		resolving: 'admin.form.mapsLinkResolving',
		short: 'admin.form.mapsLinkShort',
		unknown: 'admin.form.mapsLinkUnknown'
	} as const;
</script>

<fieldset class="flex flex-col gap-3 md:col-span-2">
	<legend class="mb-2 font-bold">{t('admin.points.location')}</legend>
	<div class="flex flex-col gap-1.5">
		<label for="{rest.id}-tautan" class="text-sm font-bold">{t('admin.form.mapsLink')}</label>
		<input
			id="{rest.id}-tautan"
			type="url"
			inputmode="url"
			placeholder="https://maps.google.com/..."
			aria-describedby="{rest.id}-tautan-hint"
			bind:value={link}
			oninput={readLink}
			class={field}
		/>
		<p
			id="{rest.id}-tautan-hint"
			aria-live="polite"
			class="flex items-center gap-1.5 text-sm {linkState === 'read'
				? 'font-bold text-success'
				: linkState === 'idle' || linkState === 'resolving'
					? 'text-ink-muted'
					: 'font-bold text-danger'}"
		>
			{#if linkState === 'read'}<Icon name="check" size="sm" />{/if}
			{#if linkState === 'resolving'}
				<span
					aria-hidden="true"
					class="size-3.5 animate-spin rounded-full border-2 border-brand border-t-transparent"
				></span>
			{/if}
			{t(MESSAGES[linkState])}
		</p>
	</div>
	<div class="grid grid-cols-2 gap-3">
		<label class="flex flex-col gap-1.5 text-sm font-bold">
			{t('admin.form.lat')}
			<input type="number" step="any" required bind:value={lat} class={field} />
		</label>
		<label class="flex flex-col gap-1.5 text-sm font-bold">
			{t('admin.form.lng')}
			<input type="number" step="any" required bind:value={lng} class={field} />
		</label>
	</div>
	<p class="text-sm text-ink-muted">{t('admin.form.locationHint')}</p>
</fieldset>
