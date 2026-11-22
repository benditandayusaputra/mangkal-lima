<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly title: string;
		readonly tone?: string;
		readonly children: Snippet;
	}

	const { id, icon, title, tone = 'bg-brand-soft text-brand', children }: Props = $props();
</script>

<section aria-labelledby={id} class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card">
	<h2 {id} class="flex items-center gap-3 text-title">
		<span
			aria-hidden="true"
			class="flex size-10 flex-none items-center justify-center rounded-xl {tone}"
		>
			<Icon name={icon} />
		</span>
		{title}
	</h2>
	{@render children()}
</section>
