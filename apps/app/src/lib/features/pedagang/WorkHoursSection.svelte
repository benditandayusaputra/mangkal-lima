<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import SettingsCard from './SettingsCard.svelte';
	import { clockLabel } from './format';
	import type { SaveState } from './settings-state.svelte';
	import type { SettingsUpdate, VendorSettings, WorkDay } from './vendor-api';
	import { WEEK, isValidWorkRange, toggleDay } from './work-hours';

	interface Props {
		readonly settings: VendorSettings;
		readonly save: SaveState;
		readonly onsave: (update: SettingsUpdate) => Promise<boolean>;
	}

	const { settings, save, onsave }: Props = $props();

	let editing = $state(false);
	let start = $state('');
	let end = $state('');
	let days = $state<WorkDay[]>([]);
	const valid = $derived(isValidWorkRange(start, end) && days.length > 0);

	function edit(): void {
		start = settings.workStart;
		end = settings.workEnd;
		days = [...settings.workDays];
		editing = true;
	}

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (!valid) return;
		if (await onsave({ workStart: start, workEnd: end, workDays: days })) editing = false;
	}

	const big = 'flex min-h-14.5 flex-1 items-center justify-center rounded-button font-bold';
	const dayChip =
		'flex min-h-11 flex-1 items-center justify-center rounded-xl text-[15px] font-bold';
</script>

<SettingsCard
	id="jam-kerja"
	icon="clock"
	tone="success"
	title={t('vendor.settings.workHours')}
	{save}
>
	{#if editing}
		<form class="flex flex-col gap-3" onsubmit={(event) => void submit(event)} novalidate>
			<div class="grid grid-cols-2 gap-3">
				<label class="flex flex-col gap-1 font-bold">
					{t('vendor.settings.start')}
					<input
						type="time"
						bind:value={start}
						required
						class="min-h-14 rounded-xl border border-line px-3"
						aria-describedby="jam-galat"
					/>
				</label>
				<label class="flex flex-col gap-1 font-bold">
					{t('vendor.settings.end')}
					<input
						type="time"
						bind:value={end}
						required
						class="min-h-14 rounded-xl border border-line px-3"
						aria-describedby="jam-galat"
					/>
				</label>
			</div>
			<p id="jam-galat" class="text-danger empty:hidden">
				{isValidWorkRange(start, end) ? '' : t('vendor.settings.hoursTooShort')}
			</p>
			<div role="group" aria-label={t('vendor.settings.workDays')} class="flex gap-1.5">
				{#each WEEK as day (day)}
					<button
						type="button"
						class="{dayChip} {days.includes(day)
							? 'bg-brand text-on-brand'
							: 'bg-canvas text-ink-subtle'}"
						aria-pressed={days.includes(day)}
						onclick={() => (days = toggleDay(days, day))}
					>
						{t(`day.${day}`)}
					</button>
				{/each}
			</div>
			<div class="flex gap-3">
				<button
					type="submit"
					class="{big} bg-brand text-on-brand"
					disabled={!valid || save === 'busy'}
				>
					{t('vendor.settings.save')}
				</button>
				<button type="button" class="{big} border border-line" onclick={() => (editing = false)}>
					{t('vendor.settings.cancel')}
				</button>
			</div>
		</form>
	{:else}
		<p class="text-[32px] font-extrabold tabular-nums">
			{t('vendor.settings.workRange', {
				start: clockLabel(settings.workStart),
				end: clockLabel(settings.workEnd)
			})}
		</p>
		<ul aria-label={t('vendor.settings.workDays')} class="flex gap-1.5">
			{#each WEEK as day (day)}
				{@const on = settings.workDays.includes(day)}
				<li
					class="{dayChip} {on
						? 'bg-brand text-on-brand'
						: 'bg-canvas text-ink-subtle line-through'}"
				>
					{t(`day.${day}`)}
				</li>
			{/each}
		</ul>
		<button type="button" class="{big} bg-brand-soft text-brand" onclick={edit}>
			{t('vendor.settings.editHours')}
		</button>
	{/if}
</SettingsCard>
