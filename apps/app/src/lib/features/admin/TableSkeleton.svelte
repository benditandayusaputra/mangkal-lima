<script lang="ts">
	interface Props {
		readonly rows?: number;
		readonly columns?: number;
	}

	const DEFAULT = { rows: 3, columns: 4 } as const;
	const { rows = DEFAULT.rows, columns = DEFAULT.columns }: Props = $props();
</script>

<div aria-hidden="true" class="flex flex-col">
	<div class="grid gap-4 py-2.5" style:grid-template-columns="repeat({columns}, minmax(0, 1fr))">
		{#each { length: columns }, column (column)}
			<span class="h-3.5 w-2/3 animate-pulse rounded-pill bg-canvas"></span>
		{/each}
	</div>
	{#each { length: rows }, row (row)}
		<div
			class="grid min-h-14 items-center gap-4 border-t border-line-soft"
			style:grid-template-columns="repeat({columns}, minmax(0, 1fr))"
		>
			{#each { length: columns }, column (column)}
				<span class="h-4 animate-pulse rounded-pill bg-canvas {column === 0 ? 'w-4/5' : 'w-1/2'}"
				></span>
			{/each}
		</div>
	{/each}
</div>
