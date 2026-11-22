<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
	import RoutePanel from '#lib/features/coba/RoutePanel.svelte';
	import SimPhone from '#lib/features/coba/SimPhone.svelte';
	import { personaInfo } from '#lib/features/coba/personas.ts';
	import { provideSimSession } from '#lib/features/coba/sim-session.svelte.ts';
	import { mainStops } from '#lib/features/pedagang/timeline.ts';

	const session = provideSimSession();

	function shareLocation(): void {
		if (session.persona === undefined) return;
		const [first] = session.plan ? mainStops(session.plan) : [];
		const location = first ? { lat: first.lat, lng: first.lng } : personaInfo(session.persona).home;
		void session.shareLocation(location, t('coba.in.location'));
	}

	async function openVendorMode(): Promise<void> {
		if (await session.openVendorMode()) await goto(resolve('/(vendor)/p'));
	}
</script>

<svelte:head>
	<title>{t('coba.title')} | {t('app.name')}</title>
	<meta name="description" content={t('coba.lead')} />
</svelte:head>

<div class="mx-auto flex max-w-6xl flex-col gap-8 px-5 pt-10 pb-16 lg:pt-14 lg:pb-24">
	<div class="flex max-w-3xl flex-col gap-3">
		<h1 class="text-heading">{t('coba.title')}</h1>
		<p class="max-w-2xl text-lead text-ink-muted">{t('coba.lead')}</p>
	</div>
	<div class="grid items-start gap-8 lg:grid-cols-[26rem_minmax(0,1fr)] lg:gap-12">
		<div class="lg:sticky lg:top-24">
			<SimPhone onlocation={shareLocation} onvendor={openVendorMode} />
		</div>
		<RoutePanel />
	</div>
</div>
