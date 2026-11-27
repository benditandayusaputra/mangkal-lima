<script lang="ts" generics="F extends VendorForm">
	import ChoiceChips from '#lib/components/form/ChoiceChips.svelte';
	import TextField from '#lib/components/form/TextField.svelte';
	import { PRODUCTS, VEHICLES } from '#lib/features/pedagang/vendor-api.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import FormStep from './FormStep.svelte';
	import HomePicker from './HomePicker.svelte';
	import WorkFields from './WorkFields.svelte';
	import type { FormErrors, VendorForm } from './vendor-form';

	interface Props {
		readonly errors: FormErrors;
		form: F;
	}

	let { form = $bindable(), ...rest }: Props = $props();
	const errors = $derived(rest.errors);

	const NICKNAME_MAX = 40;
	const STEP = { about: 1, hours: 2, home: 3, contact: 4 } as const;
	const fieldError = (key: MessageKey | undefined) => (key ? t(key) : undefined);
</script>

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
