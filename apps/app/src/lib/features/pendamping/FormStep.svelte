<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		readonly id: string;
		readonly step: number;
		readonly title: string;
		readonly children: Snippet;
	}

	const { id, step, title, children }: Props = $props();
</script>

<section aria-labelledby={id} class="flex flex-col gap-5 rounded-card bg-surface p-5 shadow-card">
	<h2 {id} class="flex items-center gap-3 text-title">
		<span
			aria-hidden="true"
			class="flex size-8 flex-none items-center justify-center rounded-full bg-brand text-base text-on-brand"
		>
			{step}
		</span>
		{title}
	</h2>
	{@render children()}
</section>
