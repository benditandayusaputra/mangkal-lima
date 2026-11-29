<script lang="ts">
	import { tick } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { messageKeyForCode, ApiError } from '#lib/api/errors.ts';
	import Icon from '#lib/components/Icon.svelte';
	import ConsentFields from '#lib/features/pendamping/ConsentFields.svelte';
	import VendorFields from '#lib/features/pendamping/VendorFields.svelte';
	import { registerVendor } from '#lib/features/pendamping/companion-api.ts';
	import { emptyForm, toRegistration, validate } from '#lib/features/pendamping/vendor-form.ts';
	import {
		isOutsideServiceArea,
		warnOutsideServiceArea
	} from '#lib/features/pendamping/service-area.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	let form = $state(emptyForm());
	let submitted = $state(false);
	let busy = $state(false);
	let failure = $state<MessageKey>();
	let alertBox = $state<HTMLParagraphElement>();
	const errors = $derived(submitted ? validate(form) : {});

	async function report(key: MessageKey): Promise<void> {
		failure = key;
		await tick();
		alertBox?.focus();
	}

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		submitted = true;
		failure = undefined;
		const request = toRegistration(form);
		if (request === undefined) return report('errors.validationFailed');
		busy = true;
		try {
			const vendor = await registerVendor(request);
			await goto(resolve('/(companion)/pendamping/[id]', { id: vendor.id }), {
				state: { registered: true }
			});
		} catch (error) {
			if (isOutsideServiceArea(error)) {
				warnOutsideServiceArea();
				return;
			}
			await report(error instanceof ApiError ? messageKeyForCode(error.code) : 'errors.generic');
		} finally {
			busy = false;
		}
	}
</script>

<svelte:head>
	<title>{t('companion.form.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-6">
	<a
		href={resolve('/(companion)/pendamping')}
		class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand"
	>
		<Icon name="chevronLeft" size="md" />
		{t('companion.detail.back')}
	</a>
	<div class="flex flex-col gap-2">
		<h1 class="text-heading">{t('companion.form.title')}</h1>
		<p class="text-lead text-ink-muted">{t('companion.form.lead')}</p>
	</div>

	<form class="flex flex-col gap-5" novalidate onsubmit={submit}>
		<VendorFields bind:form {errors} />

		<section
			aria-labelledby="judul-setuju"
			class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card"
		>
			<h2 id="judul-setuju" class="text-title">{t('companion.form.consent')}</h2>
			<ConsentFields
				{errors}
				bind:data={form.consentData}
				bind:whatsapp={form.consentWhatsapp}
				bind:pilot={form.consentPilot}
			/>
		</section>

		{#if failure}
			<p bind:this={alertBox} role="alert" tabindex="-1" class="font-bold text-danger">
				{t(failure)}
			</p>
		{/if}
		<div class="flex flex-col gap-2">
			<button
				type="submit"
				disabled={busy}
				class="flex min-h-14 items-center justify-center gap-2.5 rounded-button bg-brand px-5 text-[17px] font-bold text-on-brand shadow-raised"
			>
				<Icon name="userPlus" />
				{#if busy}
					{t('companion.form.submitting')}
				{:else}
					{form.nickname.trim()
						? t('companion.form.submit', { name: form.nickname.trim() })
						: t('companion.add')}
				{/if}
			</button>
			<p class="text-center text-sm text-ink-muted">{t('companion.form.note')}</p>
		</div>
	</form>
</div>
