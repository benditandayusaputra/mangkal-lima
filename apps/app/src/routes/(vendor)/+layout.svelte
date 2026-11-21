<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
</script>

<SiteHeader />
<main id="main" tabindex="-1" class="mx-auto min-h-dvh max-w-md p-4 text-lansia">
	{@render children()}
</main>
