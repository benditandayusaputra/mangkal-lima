<script lang="ts">
	import { tick } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { messageKeyForCode, ApiError } from '#lib/api/errors.ts';
	import Icon from '#lib/components/Icon.svelte';
	import ChoiceChips from '#lib/components/form/ChoiceChips.svelte';
	import TextField from '#lib/components/form/TextField.svelte';
	import { PRODUCTS, VEHICLES } from '#lib/features/pedagang/vendor-api.ts';
	import ConsentFields from '#lib/features/pendamping/ConsentFields.svelte';
	import FormStep from '#lib/features/pendamping/FormStep.svelte';
	import HomePicker from '#lib/features/pendamping/HomePicker.svelte';
	import WorkFields from '#lib/features/pendamping/WorkFields.svelte';
	import { registerVendor } from '#lib/features/pendamping/companion-api.ts';
	import { emptyForm, toRegistration, validate } from '#lib/features/pendamping/vendor-form.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	const NICKNAME_MAX = 40;
	const STEP = { about: 1, hours: 2, home: 3, contact: 4 } as const;

	const form = $state(emptyForm());
	let submitted = $state(false);
	let busy = $state(false);
	let failure = $state<MessageKey>();
	let alertBox = $state<HTMLParagraphElement>();
	const errors = $derived(submitted ? validate(form) : {});
	const fieldError = (key: MessageKey | undefined) => (key ? t(key) : undefined);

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
		<FormStep id="langkah-1" step={STEP.about} title={t('companion.form.about')}>
			<TextField
				id="nama-panggilan"
				label={t('companion.form.nickname')}
				hint={t('companion.form.nicknameHint')}
				error={fieldError(errors.nickname)}
				maxlength={NICKNAME_MAX}
				bind:value={form.nickname}
			/>
			<ChoiceChips
				name="dagangan"
				legend={t('companion.form.product')}
				choices={PRODUCTS.map((value) => ({ value, label: t(`product.${value}`) }))}
				error={fieldError(errors.product)}
				bind:value={form.product}
			/>
			<ChoiceChips
				name="kendaraan"
				legend={t('companion.form.vehicle')}
				choices={VEHICLES.map((value) => ({
					value,
					label: t(`vehicle.${value}`),
					hint: t(`vehicle.range.${value}`)
				}))}
				error={fieldError(errors.vehicle)}
				bind:value={form.vehicle}
			/>
			<ChoiceChips
				name="usia"
				legend={t('companion.form.age')}
				choices={[
					{ value: 'UNDER_60', label: t('age.UNDER_60') },
					{ value: 'AGE_60_PLUS', label: t('age.AGE_60_PLUS') }
				]}
				error={fieldError(errors.ageGroup)}
				bind:value={form.ageGroup}
			/>
		</FormStep>

		<FormStep id="langkah-2" step={STEP.hours} title={t('companion.form.hours')}>
			<WorkFields
				{errors}
				bind:start={form.workStart}
				bind:end={form.workEnd}
				bind:days={form.workDays}
			/>
		</FormStep>

		<FormStep id="langkah-3" step={STEP.home} title={t('companion.form.home')}>
			<HomePicker error={fieldError(errors.home)} bind:value={form.home} />
		</FormStep>

		<FormStep id="langkah-4" step={STEP.contact} title={t('companion.form.contact')}>
			<TextField
				id="nomor-wa"
				label={t('companion.form.phone')}
				hint={t('companion.form.phoneHint')}
				error={fieldError(errors.phone)}
				type="tel"
				autocomplete="off"
				inputmode="tel"
				bind:value={form.phone}
			/>
			<label class="flex cursor-pointer items-start gap-3">
				<input
					type="checkbox"
					bind:checked={form.sendToCompanion}
					class="mt-1 size-6 flex-none accent-brand"
				/>
				<span>{t('companion.form.sendToCompanion')}</span>
			</label>
		</FormStep>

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
