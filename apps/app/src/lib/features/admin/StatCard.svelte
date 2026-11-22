<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';

	interface Props {
		readonly icon: IconName;
		readonly label: string;
		readonly value: string;
		readonly hint?: string;
	}

	const { icon, label, value, hint }: Props = $props();
</script>

<div class="flex flex-col gap-2 rounded-card bg-surface p-4 shadow-card">
	<span class="flex items-center gap-2 text-sm font-bold text-ink-muted">
		<Icon name={icon} size="md" class="text-brand" />
		{label}
	</span>
	<span class="mt-auto text-heading tabular-nums">{value}</span>
	{#if hint}
		<span class="text-sm text-ink-muted">{hint}</span>
	{/if}
</div>
