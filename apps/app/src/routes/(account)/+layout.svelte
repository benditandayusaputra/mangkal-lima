<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import type { LayoutProps } from './$types';

	const { data, children }: LayoutProps = $props();
</script>

<SiteHeader signedIn role={data.user?.role} />
<main id="main" tabindex="-1" class="mx-auto max-w-2xl px-5 pt-10 pb-16">
	{@render children()}
</main>
