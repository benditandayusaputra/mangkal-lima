<script lang="ts">
	import { tick } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { dayLabel, jakartaClock, jakartaDate } from '#lib/features/pedagang/format.ts';
	import ChatOut from './ChatOut.svelte';
	import ChatSuggestions from './ChatSuggestions.svelte';
	import DaySummary from './DaySummary.svelte';
	import type { ChatButton } from './sim-api';
	import { useSimSession } from './sim-session.svelte';

	interface Props {
		readonly onlocation: () => void;
		readonly onvendor: () => void;
	}

	const { onlocation, onvendor }: Props = $props();
	const session = useSimSession();

	let scroller = $state<HTMLDivElement>();

	const untouched = $derived(session.entries.every((entry) => entry.kind === 'out'));
	const day = $derived(session.clock ? dayLabel(jakartaDate(Date.parse(session.clock))) : '');

	function time(at: string): string {
		return at ? jakartaClock(Date.parse(at)) : '';
	}

	function scrollToEnd(...changes: readonly unknown[]): void {
		if (changes.length === 0) return;
		void tick().then(() => {
			scroller?.scrollTo({ top: scroller.scrollHeight, behavior: 'smooth' });
		});
	}

	$effect(() => {
		scrollToEnd(session.entries.length, session.dayFinished, session.busy);
	});
</script>

<div
	bind:this={scroller}
	role="log"
	aria-label={t('coba.chat.label')}
	class="flex-1 overflow-y-auto bg-canvas px-3 py-4"
>
	<ol class="flex flex-col gap-3">
		{#if day}
			<li
				class="self-center rounded-pill bg-surface px-3 py-1 text-xs font-semibold text-ink-muted shadow-card"
			>
				{day}
			</li>
		{/if}
		{#each session.entries as entry (entry.id)}
			{#if entry.kind === 'out'}
				<li class="flex flex-col items-start">
					<ChatOut
						message={entry.message}
						time={time(entry.at)}
						disabled={session.busy}
						onpress={(button: ChatButton) => {
							void session.press(button);
						}}
						{onlocation}
					/>
				</li>
			{:else if entry.kind === 'in'}
				<li class="flex flex-col items-end">
					<p
						class="flex max-w-[80%] items-center gap-2 rounded-2xl rounded-tr-md bg-brand px-3.5 py-2 text-[15px] font-semibold text-on-brand"
					>
						<Icon name={entry.icon} size="sm" />{entry.text}
						<span class="text-xs font-normal text-on-brand-muted">{time(entry.at)}</span>
					</p>
				</li>
			{:else}
				<li class="flex flex-col items-center">
					<span
						class="flex items-center gap-1.5 rounded-pill bg-ink px-3 py-1 text-xs font-bold text-canvas"
					>
						<Icon name="clock" size="sm" />{t('coba.clock.advanced', { time: time(entry.at) })}
					</span>
				</li>
			{/if}
		{/each}
	</ol>
	{#if session.busy}
		<p role="status" class="mt-3 flex items-center gap-2 text-sm font-semibold text-ink-muted">
			<span
				aria-hidden="true"
				class="size-5 animate-spin rounded-full border-[3px] border-brand-soft border-t-brand"
			></span>
			{t('coba.waiting')}
		</p>
	{/if}
	{#if untouched && !session.dayFinished}
		<ChatSuggestions {onlocation} />
	{/if}
	{#if session.failed}
		<p
			role="alert"
			class="mt-3 rounded-xl bg-danger-soft px-3 py-2 text-sm font-semibold text-danger"
		>
			{t('coba.chat.failed')}
		</p>
	{/if}
	{#if session.dayFinished}
		<DaySummary {onvendor} />
	{/if}
</div>
