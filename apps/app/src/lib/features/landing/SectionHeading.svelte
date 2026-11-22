<script lang="ts">
	import { reveal } from '#lib/util/reveal.ts';

	interface Props {
		readonly title: string;
		readonly lead: string;
	}

	const { title, lead }: Props = $props();
</script>

<div use:reveal class="flex max-w-3xl flex-col gap-3">
	<h2 class="text-heading">{title}</h2>
	<p class="max-w-2xl text-lead text-ink-muted">{lead}</p>
</div>
