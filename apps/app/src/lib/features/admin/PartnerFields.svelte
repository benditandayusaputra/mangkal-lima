<script lang="ts">
	import TextField from '#lib/components/form/TextField.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import LocationFields from './LocationFields.svelte';
	import type { PartnerForm } from './admin-forms';

	interface Props {
		form: PartnerForm;
	}

	const { form }: Props = $props();
	const LIMIT = { label: 120, owner: 80, contact: 80, note: 280, capacity: 100, fee: 1_000_000 };
	const field = 'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
</script>

<TextField
	id="mitra-nama"
	label={t('admin.points.label')}
	maxlength={LIMIT.label}
	required
	bind:value={form.label}
/>
<TextField
	id="mitra-pemilik"
	label={t('admin.partners.owner')}
	maxlength={LIMIT.owner}
	required
	bind:value={form.ownerName}
/>
<TextField
	id="mitra-kontak"
	label={t('admin.partners.contact')}
	maxlength={LIMIT.contact}
	bind:value={form.contact}
/>
<LocationFields id="mitra-lokasi" bind:lat={form.lat} bind:lng={form.lng} />
<div class="grid grid-cols-2 gap-3">
	<label class="flex flex-col gap-1.5 font-bold">
		{t('admin.partners.openFrom')}
		<input type="time" bind:value={form.openFrom} class={field} />
	</label>
	<label class="flex flex-col gap-1.5 font-bold">
		{t('admin.partners.openTo')}
		<input type="time" bind:value={form.openTo} class={field} />
	</label>
	<label class="flex flex-col gap-1.5 font-bold">
		{t('admin.form.capacity')}
		<input type="number" min="1" max={LIMIT.capacity} bind:value={form.capacity} class={field} />
	</label>
	<label class="flex flex-col gap-1.5 font-bold">
		{t('admin.partners.fee')}
		<input type="number" min="0" max={LIMIT.fee} bind:value={form.feePerDay} class={field} />
	</label>
</div>
<div class="flex flex-col gap-3">
	<TextField
		id="mitra-catatan"
		label={t('admin.partners.note')}
		maxlength={LIMIT.note}
		bind:value={form.note}
	/>
	<label class="flex items-center gap-3">
		<input type="checkbox" bind:checked={form.sheltered} class="size-5 accent-brand" />
		{t('admin.form.sheltered')}
	</label>
	<label class="flex items-center gap-3">
		<input type="checkbox" bind:checked={form.active} class="size-5 accent-brand" />
		{t('admin.form.active')}
	</label>
</div>
