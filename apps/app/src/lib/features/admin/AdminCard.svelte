<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly title: string;
		readonly lead?: string;
		readonly aside?: Snippet;
		readonly children: Snippet;
	}

	const { id, icon, title, lead, aside, children }: Props = $props();
</script>

<section
	aria-labelledby={id}
	class="flex min-w-0 flex-col gap-4 rounded-card bg-surface p-5 shadow-card"
>
	<div class="flex flex-wrap items-start justify-between gap-3">
		<div class="flex min-w-0 items-start gap-3">
			<span
				aria-hidden="true"
				class="flex size-10 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
			>
				<Icon name={icon} />
			</span>
			<div class="flex min-w-0 flex-col gap-1">
				<h2 {id} class="text-title">{title}</h2>
				{#if lead}
					<p class="text-sm text-ink-muted">{lead}</p>
				{/if}
			</div>
		</div>
		{@render aside?.()}
	</div>
	{@render children()}
</section>
