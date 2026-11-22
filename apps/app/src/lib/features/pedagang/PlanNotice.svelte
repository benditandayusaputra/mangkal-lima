<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';
	import { TONE_BADGE, type Tone } from './tones';

	interface Props {
		readonly icon: IconName;
		readonly tone: Tone;
		readonly title: string;
		readonly body?: string;
		readonly onretry?: () => void;
		readonly alert?: boolean;
	}

	const { icon, tone, title, body, onretry, alert = false }: Props = $props();
</script>

<section
	role={alert ? 'alert' : 'status'}
	class="flex flex-col gap-4 rounded-sheet bg-surface p-5 shadow-card"
>
	<div class="flex items-start gap-4">
		<span
			aria-hidden="true"
			class="flex size-14 flex-none items-center justify-center rounded-2xl {TONE_BADGE[tone]}"
		>
			<Icon name={icon} size="lg" />
		</span>
		<div class="flex flex-col gap-1">
			<h2 class="text-[23px] leading-tight font-extrabold">{title}</h2>
			{#if body}
				<p>{body}</p>
			{/if}
		</div>
	</div>
	{#if onretry}
		<button
			type="button"
			class="flex min-h-14 items-center justify-center rounded-button bg-brand font-bold text-on-brand"
			onclick={onretry}
		>
			{t('action.retry')}
		</button>
	{/if}
</section>
