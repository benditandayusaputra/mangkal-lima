<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { TONE_BADGE, TONE_TEXT, type Tone } from '#lib/features/pedagang/tones.ts';

	interface Props {
		readonly icon: IconName;
		readonly tone: Tone;
		readonly title: string;
		readonly hint?: string;
		readonly disabled?: boolean;
		readonly onclick: () => void;
	}

	const { icon, tone, title, hint, disabled = false, onclick }: Props = $props();
</script>

<button
	type="button"
	class="flex min-h-22 w-full items-center gap-4 rounded-[22px] bg-surface p-4 text-left shadow-card disabled:opacity-60"
	{disabled}
	{onclick}
>
	<span
		aria-hidden="true"
		class="flex size-14 flex-none items-center justify-center rounded-[18px] {TONE_BADGE[tone]}"
	>
		<Icon name={icon} size="lg" />
	</span>
	<span class="flex flex-1 flex-col gap-0.5">
		<span class="text-2xl leading-tight font-extrabold {TONE_TEXT[tone]}">{title}</span>
		{#if hint}
			<span class="text-[17px] text-ink-muted">{hint}</span>
		{/if}
	</span>
	<Icon name="chevronRight" class="text-ink-subtle" />
</button>
