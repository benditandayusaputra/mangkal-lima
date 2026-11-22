<script lang="ts">
	import type { WorkDay } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import { WORK_DAYS, type FormErrors } from './vendor-form';

	interface Props {
		readonly errors: FormErrors;
		start: string;
		end: string;
		days: WorkDay[];
	}

	let { start = $bindable(), end = $bindable(), days = $bindable(), ...rest }: Props = $props();
	const errors = $derived(rest.errors);

	const field =
		'min-h-13 w-full rounded-xl border-[1.5px] border-line bg-surface px-4 text-[17px] text-ink';
</script>

<div class="grid grid-cols-2 gap-3">
	<div class="flex flex-col gap-1.5">
		<label for="jam-mulai" class="font-bold">{t('companion.form.start')}</label>
		<input id="jam-mulai" type="time" required bind:value={start} class={field} />
	</div>
	<div class="flex flex-col gap-1.5">
		<label for="jam-selesai" class="font-bold">{t('companion.form.end')}</label>
		<input
			id="jam-selesai"
			type="time"
			required
			bind:value={end}
			aria-describedby={errors.hours ? 'jam-error' : undefined}
			class={field}
		/>
	</div>
</div>
{#if errors.hours}
	<p id="jam-error" class="text-sm font-bold text-danger">{t(errors.hours)}</p>
{/if}

<fieldset class="flex flex-col gap-2" aria-describedby={errors.days ? 'hari-error' : undefined}>
	<legend class="mb-2 font-bold">{t('companion.form.days')}</legend>
	<div class="grid grid-cols-7 gap-1.5">
		{#each WORK_DAYS as day (day)}
			<label
				class="flex min-h-12 cursor-pointer items-center justify-center rounded-xl border-[1.5px] border-line bg-surface font-bold has-checked:border-brand has-checked:bg-brand has-checked:text-on-brand has-focus-visible:outline-3 has-focus-visible:outline-offset-3 has-focus-visible:outline-focus"
			>
				<input type="checkbox" value={day} bind:group={days} class="sr-only" />
				<span aria-hidden="true">{t(`day.short.${day}`)}</span>
				<span class="sr-only">{t(`day.${day}`)}</span>
			</label>
		{/each}
	</div>
	{#if errors.days}
		<p id="hari-error" class="text-sm font-bold text-danger">{t(errors.days)}</p>
	{/if}
</fieldset>
