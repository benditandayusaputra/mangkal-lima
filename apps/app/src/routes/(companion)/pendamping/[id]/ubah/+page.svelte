<script lang="ts">
	import { onMount, tick } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import { messageKeyForCode, ApiError } from '#lib/api/errors.ts';
	import Icon from '#lib/components/Icon.svelte';
	import VendorFields from '#lib/features/pendamping/VendorFields.svelte';
	import { fetchVendor, updateVendor } from '#lib/features/pendamping/companion-api.ts';
	import {
		editForm,
		toUpdate,
		validate,
		type VendorEditForm
	} from '#lib/features/pendamping/vendor-form.ts';
	import {
		isOutsideServiceArea,
		warnOutsideServiceArea
	} from '#lib/features/pendamping/service-area.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	const id = page.params.id ?? '';
	const detail = resolve('/(companion)/pendamping/[id]', { id });

	let form = $state<VendorEditForm>();
	let load = $state<'loading' | 'ready' | 'notFound' | 'error'>('loading');
	let submitted = $state(false);
	let busy = $state(false);
	let failure = $state<MessageKey>();
	let alertBox = $state<HTMLParagraphElement>();
	const errors = $derived(submitted && form ? validate(form) : {});

	async function refresh(): Promise<void> {
		load = 'loading';
		try {
			form = editForm(await fetchVendor(id));
			load = 'ready';
		} catch (error) {
			load = error instanceof ApiError && error.code === 'NOT_FOUND' ? 'notFound' : 'error';
		}
	}

	onMount(() => {
		void refresh();
	});

	async function report(key: MessageKey): Promise<void> {
		failure = key;
		await tick();
		alertBox?.focus();
	}

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (form === undefined) return;
		submitted = true;
		failure = undefined;
		const request = toUpdate(form);
		if (request === undefined) return report('errors.validationFailed');
		busy = true;
		try {
			await updateVendor(id, request);
			await goto(detail, { state: { updated: true } });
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
	<title>{t('companion.edit.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-6">
	<a href={detail} class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand">
		<Icon name="chevronLeft" size="md" />
		{t('companion.edit.back')}
	</a>
	<div class="flex flex-col gap-2">
		<h1 class="text-heading">{t('companion.edit.title')}</h1>
		<p class="text-lead text-ink-muted">{t('companion.edit.lead')}</p>
	</div>

	{#if load === 'loading'}
		<p class="sr-only" role="status">{t('companion.detail.loading')}</p>
		<div aria-hidden="true" class="h-96 animate-pulse rounded-card bg-surface shadow-card"></div>
	{:else if load === 'notFound'}
		<p class="font-bold">{t('companion.detail.notFound')}</p>
	{:else if load === 'error' || form === undefined}
		<p role="alert" class="font-bold text-danger">{t('errors.generic')}</p>
		<button
			type="button"
			class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line font-bold"
			onclick={() => void refresh()}
		>
			<Icon name="refresh" />
			{t('action.retry')}
		</button>
	{:else}
		<form class="flex flex-col gap-5" novalidate onsubmit={submit}>
			<VendorFields bind:form {errors} />

			<section
				aria-labelledby="judul-jadwal"
				class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card"
			>
				<h2 id="judul-jadwal" class="text-title">{t('companion.edit.schedule')}</h2>
				<label class="flex cursor-pointer items-start gap-3">
					<input
						type="checkbox"
						bind:checked={form.consentWhatsapp}
						aria-describedby={errors.whatsapp ? 'setuju-wa-error' : undefined}
						class="mt-1 size-6 flex-none accent-brand"
					/>
					<span>{t('companion.form.consentWhatsapp')}</span>
				</label>
				{#if errors.whatsapp}
					<p id="setuju-wa-error" class="pl-9 text-sm font-bold text-danger">
						{t(errors.whatsapp)}
					</p>
				{/if}
				<label class="flex cursor-pointer items-start gap-3">
					<input
						type="checkbox"
						bind:checked={form.remindersEnabled}
						class="mt-1 size-6 flex-none accent-brand"
					/>
					<span>{t('companion.edit.reminders')}</span>
				</label>
				<label class="flex cursor-pointer items-start gap-3">
					<input
						type="checkbox"
						bind:checked={form.trialOptIn}
						class="mt-1 size-6 flex-none accent-brand"
					/>
					<span>{t('companion.edit.trial')}</span>
				</label>
			</section>

			{#if failure}
				<p bind:this={alertBox} role="alert" tabindex="-1" class="font-bold text-danger">
					{t(failure)}
				</p>
			{/if}
			<button
				type="submit"
				disabled={busy}
				class="flex min-h-14 items-center justify-center gap-2.5 rounded-button bg-brand px-5 text-[17px] font-bold text-on-brand shadow-raised"
			>
				<Icon name="check" />
				{busy ? t('companion.edit.submitting') : t('companion.edit.submit')}
			</button>
		</form>
	{/if}
</div>
