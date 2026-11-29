<script lang="ts">
	import { goto, refreshAll } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { roleHome, needsPasskeySetup } from '#lib/auth/roles.ts';
	import { signOut } from '#lib/auth/sign-out.ts';
	import Icon from '#lib/components/Icon.svelte';
	import AccountPasskeys from '#lib/features/akun/AccountPasskeys.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { PageProps } from './$types';

	const { data }: PageProps = $props();

	let leaving = $state(false);
	let leaveFailed = $state(false);

	async function leave(): Promise<void> {
		leaving = true;
		leaveFailed = false;
		try {
			await signOut();
			await goto(resolve('/(public)/masuk'), { replaceState: true, invalidateAll: true });
		} catch {
			leaveFailed = true;
		} finally {
			leaving = false;
		}
	}
</script>

<svelte:head>
	<title>{t('account.title')} | {t('app.name')}</title>
</svelte:head>

<div class="flex flex-col gap-6">
	{#if data.user}
		<a
			href={resolve(roleHome(data.user.role))}
			class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand"
		>
			<Icon name="chevronLeft" size="md" />
			{t(`account.back.${data.user.role}`)}
		</a>
	{/if}
	<div class="flex flex-col gap-2">
		<h1 class="text-heading">{t('account.title')}</h1>
		<p class="text-lead text-ink-muted">{data.user?.displayName ?? t('account.lead')}</p>
	</div>
	{#if data.user && needsPasskeySetup(data.user)}
		<p role="alert" class="flex items-start gap-3 rounded-card bg-accent-soft p-4 font-bold">
			<Icon name="shield" class="mt-0.5 text-accent-text" />
			{t('account.required')}
		</p>
	{/if}
	<AccountPasskeys onadded={() => void refreshAll()} />
	<div class="flex flex-col gap-2">
		<button
			type="button"
			class="flex min-h-14 items-center justify-center gap-2.5 rounded-button border-[1.5px] border-line bg-surface px-5 font-bold text-danger"
			disabled={leaving}
			onclick={() => void leave()}
		>
			<Icon name="logout" />
			{leaving ? t('account.signingOut') : t('account.signOut')}
		</button>
		{#if leaveFailed}
			<p role="alert" class="text-danger">{t('errors.generic')}</p>
		{/if}
	</div>
</div>
