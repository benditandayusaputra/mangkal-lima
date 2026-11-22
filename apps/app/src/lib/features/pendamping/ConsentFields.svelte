<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
	import type { FormErrors } from './vendor-form';

	interface Props {
		readonly errors: FormErrors;
		data: boolean;
		whatsapp: boolean;
		pilot: boolean;
	}

	let {
		data = $bindable(),
		whatsapp = $bindable(),
		pilot = $bindable(),
		...rest
	}: Props = $props();
	const errors = $derived(rest.errors);

	const row = 'flex cursor-pointer items-start gap-3';
	const box = 'mt-1 size-6 flex-none accent-brand';
	const fail = 'pl-9 text-sm font-bold text-danger';
</script>

<div class="flex flex-col gap-4">
	<label class={row}>
		<input
			type="checkbox"
			bind:checked={data}
			aria-describedby={errors.consent ? 'setuju-data-error' : undefined}
			class={box}
		/>
		<span>{t('companion.form.consentData')}</span>
	</label>
	{#if errors.consent}
		<p id="setuju-data-error" class={fail}>{t(errors.consent)}</p>
	{/if}
	<label class={row}>
		<input
			type="checkbox"
			bind:checked={whatsapp}
			aria-describedby={errors.whatsapp ? 'setuju-wa-error' : undefined}
			class={box}
		/>
		<span>{t('companion.form.consentWhatsapp')}</span>
	</label>
	{#if errors.whatsapp}
		<p id="setuju-wa-error" class={fail}>{t(errors.whatsapp)}</p>
	{/if}
	<label class={row}>
		<input type="checkbox" bind:checked={pilot} class={box} />
		<span>{t('companion.form.consentPilot')}</span>
	</label>
	<p class="rounded-xl bg-canvas p-4 text-sm text-ink-muted">{t('companion.form.pdp')}</p>
	<a href={resolve('/(public)/privasi')} class="self-start font-bold text-brand">
		{t('companion.form.privacyLink')}
	</a>
</div>
