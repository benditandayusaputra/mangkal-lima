<script lang="ts">
	import TextField from '#lib/components/form/TextField.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import LocationFields from './LocationFields.svelte';
	import { STOP_POINT_KINDS, type StopPointForm } from './admin-forms';

	interface Props {
		form: StopPointForm;
	}

	const { form }: Props = $props();
	const LABEL_MAX = 120;
	const CAPACITY_MAX = 100;
	const field = 'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
</script>

<TextField
	id="titik-nama"
	label={t('admin.points.label')}
	maxlength={LABEL_MAX}
	required
	bind:value={form.label}
/>
<label class="flex flex-col gap-1.5 font-bold">
	{t('admin.points.kind')}
	<select bind:value={form.kind} class={field}>
		{#each STOP_POINT_KINDS as kind (kind)}
			<option value={kind}>{t(`kind.${kind}`)}</option>
		{/each}
	</select>
</label>
<LocationFields id="titik-lokasi" bind:lat={form.lat} bind:lng={form.lng} />
<div class="flex flex-col gap-3">
	<label class="flex flex-col gap-1.5 font-bold">
		{t('admin.form.capacity')}
		<input type="number" min="1" max={CAPACITY_MAX} bind:value={form.capacity} class={field} />
	</label>
	<label class="flex items-center gap-3">
		<input type="checkbox" bind:checked={form.sheltered} class="size-5 accent-brand" />
		{t('admin.form.sheltered')}
	</label>
	<label class="flex items-center gap-3">
		<input type="checkbox" bind:checked={form.active} class="size-5 accent-brand" />
		{t('admin.form.active')}
	</label>
</div>
