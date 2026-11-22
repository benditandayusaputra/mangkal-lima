<script lang="ts">
	import { onMount } from 'svelte';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import HistoryCard from '#lib/features/pendamping/HistoryCard.svelte';
	import LoginLinkCard from '#lib/features/pendamping/LoginLinkCard.svelte';
	import RevokeCard from '#lib/features/pendamping/RevokeCard.svelte';
	import VendorPlanCard from '#lib/features/pendamping/VendorPlanCard.svelte';
	import VendorSettingsCard from '#lib/features/pendamping/VendorSettingsCard.svelte';
	import { VendorDetailState } from '#lib/features/pendamping/vendor-detail.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	const detail = new VendorDetailState(page.params.id ?? '');
	const justRegistered = page.state.registered === true;

	onMount(() => {
		void detail.refresh();
	});
</script>

<svelte:head>
	<title>{detail.vendor?.nickname ?? t('companion.home.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-5">
	<a
		href={resolve('/(companion)/pendamping')}
		class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand"
	>
		<Icon name="chevronLeft" size="md" />
		{t('companion.detail.back')}
	</a>

	{#if detail.load === 'loading'}
		<h1 class="sr-only">{t('companion.detail.loading')}</h1>
		<p class="sr-only" role="status">{t('companion.detail.loading')}</p>
		<div aria-hidden="true" class="flex flex-col gap-4">
			<div class="h-16 w-2/3 animate-pulse rounded-card bg-surface"></div>
			<div class="h-56 animate-pulse rounded-card bg-surface shadow-card"></div>
		</div>
	{:else if detail.load === 'notFound'}
		<h1 class="text-heading">{t('companion.detail.notFound')}</h1>
	{:else if detail.load === 'error' || detail.vendor === undefined}
		<h1 class="text-heading">{t('errors.generic')}</h1>
		<button
			type="button"
			class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line font-bold"
			onclick={() => void detail.refresh()}
		>
			<Icon name="refresh" />
			{t('action.retry')}
		</button>
	{:else}
		{@const vendor = detail.vendor}
		<div class="flex flex-col gap-2">
			<h1 class="text-heading">{vendor.nickname}</h1>
			<p class="text-ink-muted">
				{t('companion.detail.meta', {
					product: t(`product.${vendor.product}`),
					vehicle: t(`vehicle.${vendor.vehicle}`).toLowerCase(),
					age: t(`age.${vendor.ageGroup}`).toLowerCase(),
					start: clockLabel(vendor.workStart),
					end: clockLabel(vendor.workEnd)
				})}
			</p>
		</div>
		{#if justRegistered}
			<p
				role="status"
				class="flex items-start gap-3 rounded-card bg-success-soft p-4 font-bold text-success"
			>
				<Icon name="check" class="mt-0.5" />
				{t('companion.detail.registered')}
			</p>
		{/if}
		<LoginLinkCard
			name={vendor.nickname}
			link={detail.link}
			status={detail.linkState}
			onsend={() => detail.sendLink()}
		/>
		<VendorPlanCard plan={detail.plan} />
		<HistoryCard history={detail.history} />
		<VendorSettingsCard {vendor} />
		<RevokeCard
			name={vendor.nickname}
			status={detail.revokeState}
			onrevoke={() => detail.revoke()}
		/>
	{/if}
</div>
