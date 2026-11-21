<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
</script>

<SiteHeader />
<main id="main" tabindex="-1" class="mx-auto max-w-3xl p-6">
	{@render children()}
</main>
