<script lang="ts">
	import { onMount } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { endDeletedSession } from '#lib/auth/sign-out.ts';
	import { feedback } from '#lib/components/feedback.svelte.ts';
	import Icon from '#lib/components/Icon.svelte';
	import GoodsSection from '#lib/features/pedagang/GoodsSection.svelte';
	import LeaveSection from '#lib/features/pedagang/LeaveSection.svelte';
	import PasskeySection from '#lib/features/pedagang/PasskeySection.svelte';
	import PlanNotice from '#lib/features/pedagang/PlanNotice.svelte';
	import SignOutSection from '#lib/features/pedagang/SignOutSection.svelte';
	import SettingsCard from '#lib/features/pedagang/SettingsCard.svelte';
	import SwitchSection from '#lib/features/pedagang/SwitchSection.svelte';
	import WorkHoursSection from '#lib/features/pedagang/WorkHoursSection.svelte';
	import { SettingsState } from '#lib/features/pedagang/settings-state.svelte.ts';
	import type { SettingsUpdate } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';

	const prefs = new SettingsState();

	onMount(() => {
		void prefs.refresh();
	});

	async function leave(): Promise<void> {
		if (!(await prefs.leave())) return;
		await endDeletedSession();
		await goto(resolve('/(public)/masuk'), { replaceState: true });
		feedback.show({ title: t('vendor.settings.leaveDone'), icon: 'check' });
	}
</script>

<svelte:head>
	<title>{t('vendor.settings.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-4 p-4">
	<h1 class="text-[32px] leading-tight font-extrabold tracking-tight">
		{t('vendor.settings.title')}
	</h1>
	{#if prefs.load === 'loading'}
		<p class="sr-only" role="status">{t('vendor.state.loading')}</p>
		<div aria-hidden="true" class="h-64 animate-pulse rounded-3xl bg-surface shadow-card"></div>
	{:else if prefs.load === 'error' || prefs.settings === undefined}
		<PlanNotice
			icon="wifiOff"
			tone="danger"
			title={t('errors.generic')}
			onretry={() => void prefs.refresh()}
			alert
		/>
	{:else}
		<WorkHoursSection
			settings={prefs.settings}
			save={prefs.stateOf('hours')}
			onsave={(update: SettingsUpdate) => prefs.update('hours', update)}
		/>
		<SwitchSection
			id="pengingat"
			icon="bell"
			tone="accent"
			title={t('vendor.settings.reminders')}
			hint={t('vendor.settings.remindersHint')}
			checked={prefs.settings.remindersEnabled}
			save={prefs.stateOf('reminders')}
			ontoggle={(on: boolean) => void prefs.update('reminders', { remindersEnabled: on })}
		/>
		<SwitchSection
			id="titik-coba"
			icon="sparkle"
			tone="info"
			title={t('vendor.settings.trial')}
			hint={t('vendor.settings.trialHint')}
			checked={prefs.settings.trialOptIn}
			save={prefs.stateOf('trial')}
			ontoggle={(on: boolean) => void prefs.update('trial', { trialOptIn: on })}
		/>
		<GoodsSection
			settings={prefs.settings}
			save={prefs.stateOf('goods')}
			onsave={(update: SettingsUpdate) => prefs.update('goods', update)}
		/>
		<SettingsCard
			id="rumah"
			icon="home"
			tone="success"
			title={t('vendor.settings.home')}
			save={prefs.stateOf('home')}
		>
			<p class="text-ink-subtle">{t('vendor.settings.homeHint')}</p>
			<button
				type="button"
				class="flex min-h-14.5 items-center justify-center gap-2.5 rounded-button bg-brand-soft font-bold text-brand"
				disabled={prefs.stateOf('home') === 'busy'}
				onclick={() => void prefs.useCurrentLocation()}
			>
				<Icon name="locate" />
				{prefs.stateOf('home') === 'busy'
					? t('vendor.settings.locating')
					: t('vendor.settings.useLocation')}
			</button>
		</SettingsCard>
		<h2 class="text-[17px] text-ink-muted">{t('vendor.settings.account')}</h2>
		<PasskeySection />
		<SignOutSection />
		<LeaveSection save={prefs.stateOf('leave')} onleave={() => void leave()} />
	{/if}
</div>
