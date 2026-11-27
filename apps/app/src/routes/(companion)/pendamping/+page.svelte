<script lang="ts">
	import { onMount } from 'svelte';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import VendorCard from '#lib/features/pendamping/VendorCard.svelte';
	import { listVendors, type VendorSummary } from '#lib/features/pendamping/companion-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import type { PageProps } from './$types';

	const { data }: PageProps = $props();

	let vendors = $state<VendorSummary[]>([]);
	let load = $state<'loading' | 'ready' | 'error'>('loading');

	async function refresh(): Promise<void> {
		load = 'loading';
		try {
			vendors = await listVendors();
			load = 'ready';
		} catch {
			load = 'error';
		}
	}

	onMount(() => {
		void refresh();
	});

	const addLink =
		'flex min-h-14 items-center justify-center gap-2.5 rounded-button bg-brand px-5 font-bold text-on-brand no-underline shadow-raised hover:text-on-brand';
</script>

<svelte:head>
	<title>{t('companion.home.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-6">
	{#if page.state.withdrawn === true}
		<p
			role="status"
			class="flex items-start gap-3 rounded-card bg-success-soft p-4 font-bold text-success"
		>
			<Icon name="check" class="mt-0.5" />
			{t('companion.consent.done')}
		</p>
	{/if}
	<div class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
		<div class="flex flex-col gap-1">
			{#if data.user}
				<p class="font-bold text-ink-muted">
					{t('companion.greeting', { name: data.user.displayName })}
				</p>
			{/if}
			<h1 class="text-heading">{t('companion.home.title')}</h1>
			{#if load === 'ready' && vendors.length > 0}
				<p class="text-ink-muted">{t('companion.count', { count: vendors.length })}</p>
			{/if}
		</div>
		<a href={resolve('/(companion)/pendamping/baru')} class={addLink}>
			<Icon name="userPlus" />
			{t('companion.add')}
		</a>
	</div>

	{#if load === 'loading'}
		<p class="sr-only" role="status">{t('companion.loading')}</p>
		<div aria-hidden="true" class="flex flex-col gap-3">
			<div class="h-28 animate-pulse rounded-card bg-surface shadow-card"></div>
			<div class="h-28 animate-pulse rounded-card bg-surface shadow-card"></div>
		</div>
	{:else if load === 'error'}
		<div role="alert" class="flex flex-col gap-3 rounded-card bg-surface p-5 shadow-card">
			<p class="font-bold">{t('errors.generic')}</p>
			<button
				type="button"
				class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line font-bold"
				onclick={() => void refresh()}
			>
				<Icon name="refresh" />
				{t('action.retry')}
			</button>
		</div>
	{:else if vendors.length === 0}
		<div
			class="flex flex-col items-center gap-4 rounded-card bg-surface p-8 text-center shadow-card"
		>
			<span
				aria-hidden="true"
				class="flex size-14 items-center justify-center rounded-2xl bg-brand-soft text-brand"
			>
				<Icon name="users" size="lg" />
			</span>
			<p class="text-title">{t('companion.empty')}</p>
		</div>
	{:else}
		<ul class="flex flex-col gap-3">
			{#each vendors as vendor (vendor.id)}
				<VendorCard {vendor} />
			{/each}
		</ul>
	{/if}
</div>
