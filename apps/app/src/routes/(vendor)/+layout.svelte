<script lang="ts">
	import { onMount } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { checkRole } from '#lib/auth/guard.ts';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import VendorNav from '#lib/features/pedagang/VendorNav.svelte';
	import {
		VendorSession,
		provideVendorSession
	} from '#lib/features/pedagang/vendor-session.svelte.ts';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
	const CLOCK_TICK_MS = 30_000;
	const PLAN_REFRESH_MS = 120_000;

	const session = new VendorSession();
	provideVendorSession(session);

	async function guard(): Promise<void> {
		const { user, target } = await checkRole(['VENDOR']);
		if (target !== undefined) await goto(resolve(target), { replaceState: true });
		else session.displayName = user?.displayName;
	}

	async function sync(): Promise<void> {
		const [sent] = await Promise.all([session.flush(), session.refresh()]);
		if (sent > 0) await session.refresh();
	}

	onMount(() => {
		void guard();
		void sync();
		const timer = setInterval(() => {
			session.tick();
		}, CLOCK_TICK_MS);
		const refresher = setInterval(() => {
			if (document.visibilityState === 'visible') void sync();
		}, PLAN_REFRESH_MS);
		return () => {
			clearInterval(timer);
			clearInterval(refresher);
		};
	});
</script>

<svelte:window ononline={() => void sync()} />
<svelte:document
	onvisibilitychange={() => {
		if (document.visibilityState === 'visible') {
			session.tick();
			void sync();
		}
	}}
/>

<SiteHeader signedIn role="VENDOR" />
<div class="min-h-dvh bg-canvas pb-24 text-lansia text-ink">
	<main id="main" tabindex="-1" class="mx-auto flex max-w-md flex-col gap-4 md:max-w-3xl md:pt-4">
		{@render children()}
	</main>
</div>
<VendorNav />
