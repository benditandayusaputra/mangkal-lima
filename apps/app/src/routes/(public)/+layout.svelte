<script lang="ts">
	import { onMount } from 'svelte';
	import { viewer } from '#lib/auth/viewer.svelte.ts';
	import SiteFooter from '#lib/components/SiteFooter.svelte';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();

	onMount(() => {
		if (viewer.status === 'checking') void viewer.load();
	});
</script>

<SiteHeader signedIn={viewer.status === 'signedIn'} role={viewer.user?.role} />
<main id="main" tabindex="-1">
	{@render children()}
</main>
<SiteFooter />
