<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '../Icon.svelte';
	import type { IconName } from '../icons';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly summary: string;
		readonly children: Snippet;
		open?: boolean;
	}

	let { open = $bindable(false), ...section }: Props = $props();
</script>

<details id={section.id} bind:open class="group rounded-card border-[1.5px] border-line bg-surface">
	<summary
		class="flex min-h-14 cursor-pointer list-none items-center gap-3 px-4 font-bold [&::-webkit-details-marker]:hidden"
	>
		<Icon name={section.icon} class="text-brand" />
		<span class="flex-1">{section.summary}</span>
		<Icon name="chevronRight" class="transition-transform group-open:rotate-90" />
	</summary>
	<div class="flex flex-col gap-3 px-4 pb-5">
		{@render section.children()}
	</div>
</details>
