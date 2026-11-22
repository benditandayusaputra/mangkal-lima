<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly id: string;
		lat: number | null;
		lng: number | null;
	}

	let { lat = $bindable(), lng = $bindable(), ...rest }: Props = $props();
	const field =
		'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink tabular-nums';
</script>

<fieldset class="flex flex-col gap-2" aria-describedby="{rest.id}-hint">
	<legend class="font-bold">{t('admin.points.location')}</legend>
	<p id="{rest.id}-hint" class="text-sm text-ink-muted">{t('admin.form.locationHint')}</p>
	<div class="grid grid-cols-2 gap-3">
		<label class="flex flex-col gap-1 text-sm font-bold">
			{t('admin.form.lat')}
			<input type="number" step="any" required bind:value={lat} class={field} />
		</label>
		<label class="flex flex-col gap-1 text-sm font-bold">
			{t('admin.form.lng')}
			<input type="number" step="any" required bind:value={lng} class={field} />
		</label>
	</div>
</fieldset>
