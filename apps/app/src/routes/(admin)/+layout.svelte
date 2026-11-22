<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
</script>

<SiteHeader signedIn />
<main id="main" tabindex="-1" class="mx-auto max-w-6xl p-6">
	{@render children()}
</main>
