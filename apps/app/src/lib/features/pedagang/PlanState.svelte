<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import PlanNotice from './PlanNotice.svelte';
	import type { PlanLoad } from './vendor-session.svelte';
	import type { Plan } from './vendor-api';

	interface Props {
		readonly load: PlanLoad;
		readonly status: Plan['status'] | undefined;
		readonly onretry: () => void;
	}

	const { load, status, onretry }: Props = $props();
</script>

{#if load === 'loading'}
	<p class="sr-only" role="status">{t('vendor.state.loading')}</p>
	<div
		aria-hidden="true"
		class="-mt-8 h-96 animate-pulse rounded-sheet bg-surface shadow-card"
	></div>
{:else if load === 'noPlan'}
	<PlanNotice
		icon="clock"
		tone="info"
		title={t('vendor.state.noPlanTitle')}
		body={t('vendor.state.noPlanBody')}
		{onretry}
	/>
{:else if load === 'expired'}
	<PlanNotice
		icon="logout"
		tone="accent"
		title={t('vendor.state.expiredTitle')}
		body={t('vendor.state.expiredBody')}
	/>
{:else if load === 'error'}
	<PlanNotice
		icon="wifiOff"
		tone="danger"
		title={t('errors.generic')}
		body={t('vendor.state.noSavedPlan')}
		{onretry}
		alert
	/>
{:else if status === 'DAY_OFF'}
	<PlanNotice
		icon="calendarOff"
		tone="info"
		title={t('vendor.state.dayOffTitle')}
		body={t('vendor.state.dayOffBody')}
	/>
{:else if status === 'SOLD_OUT'}
	<PlanNotice
		icon="store"
		tone="accent"
		title={t('vendor.state.soldOutTitle')}
		body={t('vendor.state.soldOutBody')}
	/>
{:else if status === 'CANCELLED'}
	<PlanNotice
		icon="ban"
		tone="danger"
		title={t('vendor.state.cancelledTitle')}
		body={t('vendor.state.cancelledBody')}
	/>
{/if}
