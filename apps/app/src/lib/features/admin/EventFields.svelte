<script lang="ts">
	import TextField from '#lib/components/form/TextField.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import LocationFields from './LocationFields.svelte';
	import type { EventForm } from './admin-forms';

	interface Props {
		form: EventForm;
	}

	const { form }: Props = $props();
	const LIMIT = { name: 120, radiusMin: 50, radiusMax: 3000, multiplierMax: 3 };
	const field = 'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
</script>

<div class="md:col-span-2">
	<TextField
		id="acara-nama"
		label={t('admin.events.name')}
		maxlength={LIMIT.name}
		required
		bind:value={form.name}
	/>
</div>
<LocationFields id="acara-lokasi" bind:lat={form.lat} bind:lng={form.lng} />
<label class="flex flex-col gap-1.5 self-start font-bold">
	{t('admin.events.radius')}
	<input
		type="number"
		min={LIMIT.radiusMin}
		max={LIMIT.radiusMax}
		step="50"
		bind:value={form.radiusM}
		class={field}
	/>
</label>
<div class="flex flex-col gap-1.5">
	<label for="acara-pengali" class="font-bold">{t('admin.events.multiplier')}</label>
	<input
		id="acara-pengali"
		type="number"
		min="0"
		max={LIMIT.multiplierMax}
		step="0.1"
		aria-describedby="acara-pengali-hint"
		bind:value={form.multiplier}
		class={field}
	/>
	<p id="acara-pengali-hint" class="text-sm text-ink-muted">{t('admin.events.multiplierHint')}</p>
</div>
<label class="flex flex-col gap-1.5 font-bold">
	{t('admin.events.startsAt')}
	<input type="datetime-local" required bind:value={form.startsAt} class={field} />
</label>
<label class="flex flex-col gap-1.5 font-bold">
	{t('admin.events.endsAt')}
	<input type="datetime-local" required bind:value={form.endsAt} class={field} />
</label>
