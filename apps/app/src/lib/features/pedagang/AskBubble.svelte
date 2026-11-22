<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';

	interface Props {
		readonly caption: string;
		readonly question: string;
	}

	const { caption, question }: Props = $props();
</script>

<div class="flex items-end gap-3">
	<span
		aria-hidden="true"
		class="flex size-12 flex-none items-center justify-center rounded-full bg-accent-soft text-accent-text"
	>
		<Icon name="chat" />
	</span>
	<div class="flex flex-1 flex-col gap-1 rounded-3xl rounded-bl-md bg-surface p-4 shadow-card">
		<span class="text-[17px] text-ink-muted">{caption}</span>
		<h1 class="text-[26px] leading-tight font-extrabold">{question}</h1>
	</div>
</div>
