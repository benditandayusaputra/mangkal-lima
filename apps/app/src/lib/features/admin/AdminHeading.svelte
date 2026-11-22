<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		readonly title: string;
		readonly lead: string;
		readonly action?: Snippet;
	}

	const { title, lead, action }: Props = $props();
</script>

<div class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
	<div class="flex flex-col gap-2">
		<h1 class="text-heading">{title}</h1>
		<p class="max-w-2xl text-ink-muted">{lead}</p>
	</div>
	{@render action?.()}
</div>
