<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import ChatAudio from './ChatAudio.svelte';
	import MiniMap from './MiniMap.svelte';
	import { buttonLook } from './chat';
	import type { ChatButton, ChatMessage } from './sim-api';

	interface Props {
		readonly message: ChatMessage;
		readonly time: string;
		readonly disabled: boolean;
		readonly onpress: (button: ChatButton) => void;
		readonly onlocation: () => void;
	}

	const { message, time, disabled, onpress, onlocation }: Props = $props();

	const action =
		'flex min-h-11 w-full items-center justify-center gap-2 rounded-xl px-3 text-[15px] font-bold disabled:opacity-60';
</script>

<div
	class="flex max-w-[85%] flex-col overflow-hidden rounded-2xl rounded-tl-md bg-surface shadow-card"
>
	{#if message.location && (message.kind === 'TEMPLATE' || message.kind === 'LOCATION')}
		<MiniMap location={message.location} label={message.label} />
	{/if}
	{#if message.kind === 'AUDIO' && message.url}
		<ChatAudio url={message.url} durationMs={message.durationMs} />
	{/if}
	{#if message.text}
		<p class="px-3 pt-2.5 text-[15px] leading-relaxed text-ink">{message.text}</p>
	{/if}
	<span class="self-end px-3 pt-0.5 pb-2 text-xs text-ink-muted">{time}</span>
	{#if message.buttons.length > 0}
		<div class="flex flex-col gap-1.5 px-2 pb-2">
			{#each message.buttons as button (button.id)}
				{@const look = buttonLook(button.id)}
				<button
					type="button"
					{disabled}
					onclick={() => {
						onpress(button);
					}}
					class="{action} {look.tone === 'neutral'
						? 'bg-brand-soft text-brand'
						: TONE_BADGE[look.tone]}"
				>
					{#if look.icon}<Icon name={look.icon} size="md" />{/if}{button.title}
				</button>
			{/each}
		</div>
	{/if}
	{#if message.kind === 'LOCATION_REQUEST'}
		<div class="px-2 pb-2">
			<button
				type="button"
				{disabled}
				onclick={onlocation}
				class="{action} bg-brand-soft text-brand"
			>
				<Icon name="locate" size="md" />{t('coba.composer.location')}
			</button>
		</div>
	{/if}
</div>
