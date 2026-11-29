<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { jakartaClock } from '#lib/features/pedagang/format.ts';
	import { PERSONAS } from './personas';
	import type { SimClockTarget } from './sim-api';
	import { clockSteps } from './sim-clock';
	import { useSimSession } from './sim-session.svelte';

	interface Props {
		readonly onvendor: () => void;
	}

	const { onvendor }: Props = $props();
	const session = useSimSession();

	const CAPTIONS: Readonly<Record<SimClockTarget, MessageKey>> = {
		MORNING: 'coba.clock.MORNING',
		NEXT_MOVE: 'coba.clock.NEXT_MOVE',
		STOP_END: 'coba.clock.STOP_END'
	};

	const steps = $derived(clockSteps(session.plan, session.clock, session.dayFinished));
	const now = $derived(session.clock ? jakartaClock(Date.parse(session.clock)) : '');
	const ready = $derived(session.status === 'ready' && !session.busy);
</script>

<div class="flex flex-col gap-3 border-b border-line-soft bg-surface px-3 py-3">
	<div role="group" aria-label={t('coba.persona.label')} class="flex gap-2 overflow-x-auto pb-0.5">
		{#each PERSONAS as persona (persona.id)}
			{@const active = session.persona === persona.id}
			<button
				type="button"
				aria-pressed={active}
				disabled={session.status === 'starting' || session.busy}
				onclick={() => {
					void session.start(persona.id);
				}}
				class="flex flex-none items-center gap-2 rounded-pill border-[1.5px] py-1 pr-3.5 pl-1 text-sm font-bold enabled:hover:border-brand disabled:opacity-50 {active
					? 'border-brand bg-brand-soft text-brand'
					: 'border-line text-ink'}"
			>
				<img src={persona.avatar} alt="" width="30" height="30" class="rounded-full" />
				{t(persona.name)}
			</button>
		{/each}
	</div>
	<div class="flex items-center justify-between gap-2">
		<h2 class="flex items-center gap-1.5 text-sm font-bold">
			<Icon name="clock" size="sm" />{t('coba.clock.title')}
		</h2>
		<button
			type="button"
			onclick={onvendor}
			disabled={session.status !== 'ready'}
			class="flex min-h-8 items-center gap-1 text-sm font-bold text-brand underline underline-offset-2 disabled:opacity-50"
		>
			{t('coba.openVendor')}<Icon name="chevronRight" size="sm" />
		</button>
	</div>
	{#if now}
		<p class="-mt-2 text-xs text-ink-muted" aria-live="polite">
			{t('coba.clock.now', { time: now })}
		</p>
	{/if}
	<div class="grid grid-cols-3 gap-2">
		{#each steps as step (step.target)}
			<button
				type="button"
				disabled={!ready || !step.enabled}
				onclick={() => {
					void session.advance(step.target);
				}}
				class="flex min-h-13 flex-col items-start justify-center rounded-xl border-[1.5px] border-line px-2.5 py-1.5 text-left enabled:hover:border-brand disabled:opacity-45"
			>
				<span class="text-base font-extrabold tabular-nums">{step.at ?? '--.--'}</span>
				<span class="text-xs leading-tight text-ink-muted">{t(CAPTIONS[step.target])}</span>
			</button>
		{/each}
	</div>
</div>
