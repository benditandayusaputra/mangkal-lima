<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import AdminNav from '#lib/features/admin/AdminNav.svelte';
	import type { LayoutProps } from './$types';

	const { data, children }: LayoutProps = $props();
</script>

<SiteHeader signedIn role={data.user?.role} />
<div class="mx-auto flex max-w-6xl flex-col gap-6 px-5 pt-6 pb-16 lg:flex-row lg:gap-10 lg:pt-10">
	<aside class="lg:sticky lg:top-24 lg:w-52 lg:flex-none lg:self-start">
		<AdminNav superadmin={data.user?.role === 'SUPERADMIN'} />
	</aside>
	<main id="main" tabindex="-1" class="flex min-w-0 flex-1 flex-col gap-6">
		{@render children()}
	</main>
</div>
