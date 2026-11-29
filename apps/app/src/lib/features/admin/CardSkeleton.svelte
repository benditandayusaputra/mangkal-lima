<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		readonly children: Snippet;
	}

	const { children }: Props = $props();
</script>

<div aria-hidden="true" class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card">
	<div class="flex items-center gap-3">
		<span class="size-10 animate-pulse rounded-xl bg-canvas"></span>
		<span class="h-5 w-48 animate-pulse rounded-pill bg-canvas"></span>
	</div>
	{@render children()}
</div>
