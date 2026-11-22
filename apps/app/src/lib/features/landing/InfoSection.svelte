<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly title: string;
		readonly children: Snippet;
	}

	const { id, icon, title, children }: Props = $props();
</script>

<section aria-labelledby={id} class="flex flex-col gap-4">
	<h2 {id} class="flex items-center gap-3 text-title">
		<span
			aria-hidden="true"
			class="flex size-10 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
		>
			<Icon name={icon} />
		</span>
		{title}
	</h2>
	{@render children()}
</section>
