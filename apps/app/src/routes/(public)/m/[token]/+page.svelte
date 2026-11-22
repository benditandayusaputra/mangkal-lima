<script lang="ts">
	import { onMount } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import PasskeyOffer from '#lib/features/masuk/PasskeyOffer.svelte';
	import { signInWithLink, type LinkStep } from '#lib/features/masuk/link-sign-in.ts';
	import PlanNotice from '#lib/features/pedagang/PlanNotice.svelte';
	import { t } from '#lib/i18n/messages.ts';

	let step = $state<LinkStep>('working');

	async function openPlan(): Promise<void> {
		await goto(resolve('/(vendor)/p'), { replaceState: true });
	}

	async function start(): Promise<void> {
		step = 'working';
		step = await signInWithLink(page.params.token ?? '');
		if (step === 'done') await openPlan();
	}

	onMount(() => {
		void start();
	});
</script>

<svelte:head>
	<title>{t('link.title')} | {t('app.name')}</title>
</svelte:head>

<div class="mx-auto flex max-w-md flex-col gap-5 px-4 pt-8 pb-16 text-lansia">
	<h1 class="text-lansia-title leading-tight font-extrabold">{t('link.title')}</h1>
	{#if step === 'working' || step === 'done'}
		<p role="status">{t('link.working')}</p>
		<div aria-hidden="true" class="h-48 animate-pulse rounded-sheet bg-surface shadow-card"></div>
	{:else if step === 'offer'}
		<PasskeyOffer onfinish={() => void openPlan()} />
	{:else if step === 'unsupported'}
		<section class="flex flex-col gap-4 rounded-sheet bg-surface p-5 shadow-card">
			<p class="font-bold">{t('passkey.unsupported')}</p>
			<p class="text-ink-muted">{t('link.browserHint')}</p>
			<button
				type="button"
				class="flex min-h-15.5 items-center justify-center rounded-button bg-brand font-bold text-on-brand"
				onclick={() => void openPlan()}
			>
				{t('link.openPlan')}
			</button>
		</section>
	{:else if step === 'expired'}
		<PlanNotice
			icon="clock"
			tone="danger"
			title={t('link.expired.title')}
			body={`${t('link.expired.body')} ${t('link.expired.help')}`}
			alert
		/>
		<a
			href={resolve('/(public)/masuk')}
			class="flex min-h-15.5 items-center justify-center gap-2 rounded-button border-[1.5px] border-line bg-surface font-bold text-ink"
		>
			<Icon name="fingerprint" />
			{t('link.otherWay')}
		</a>
	{:else}
		<PlanNotice
			icon="wifiOff"
			tone="danger"
			title={t('errors.generic')}
			onretry={() => void start()}
			alert
		/>
	{/if}
</div>
