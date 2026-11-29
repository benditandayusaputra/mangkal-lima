<script lang="ts">
	interface Props {
		readonly count: number;
	}

	const { count }: Props = $props();
</script>

{#each { length: count }, index (index)}
	<div aria-hidden="true" class="flex items-center gap-4 rounded-card bg-surface p-4 shadow-card">
		<span class="size-14 flex-none animate-pulse rounded-2xl bg-canvas"></span>
		<span class="flex flex-1 flex-col gap-2">
			<span class="h-8 w-16 animate-pulse rounded-lg bg-canvas"></span>
			<span class="h-3.5 w-24 animate-pulse rounded-pill bg-canvas"></span>
		</span>
	</div>
{/each}
