<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { ActionState } from './history-state.svelte';
	import { OUTCOME_LOOK, TONE_BADGE } from './tones';
	import type { DayOutcome } from './vendor-api';

	interface Props {
		readonly status: ActionState;
		readonly answered: DayOutcome | undefined;
		readonly onanswer: (outcome: DayOutcome) => void;
	}

	const { status, answered, onanswer }: Props = $props();
	const OUTCOMES: readonly DayOutcome[] = ['LEBIH_LAKU', 'SAMA', 'KURANG_LAKU'];
</script>

<section aria-labelledby="hasil-hari" class="flex flex-col gap-3 rounded-3xl bg-accent-soft p-5">
	<span class="text-[17px] font-bold text-accent-text">{t('vendor.history.todayLabel')}</span>
	<h2 id="hasil-hari" class="text-[23px] leading-tight font-extrabold">
		{t('vendor.history.question')}
	</h2>
	{#if answered}
		{@const look = OUTCOME_LOOK[answered]}
		<p class="flex items-center gap-3 rounded-button bg-surface p-3 font-bold">
			<span
				aria-hidden="true"
				class="flex size-10 items-center justify-center rounded-xl {TONE_BADGE[look.tone]}"
			>
				<Icon name={look.icon} />
			</span>
			{t('vendor.history.outcome', { outcome: t(look.label) })}
		</p>
	{:else}
		<p class="text-ink-muted">{t('vendor.history.questionHint')}</p>
		{#each OUTCOMES as outcome (outcome)}
			{@const look = OUTCOME_LOOK[outcome]}
			<button
				type="button"
				class="flex min-h-15 items-center gap-3 rounded-button border-[1.5px] border-transparent bg-surface px-3 text-left font-bold hover:border-brand"
				disabled={status === 'busy'}
				onclick={() => {
					onanswer(outcome);
				}}
			>
				<span
					aria-hidden="true"
					class="flex size-10 items-center justify-center rounded-xl {TONE_BADGE[look.tone]}"
				>
					<Icon name={look.icon} />
				</span>
				{t(look.label)}
			</button>
		{/each}
		{#if status === 'failed'}
			<p role="alert" class="text-danger">{t('errors.generic')}</p>
		{/if}
	{/if}
</section>
