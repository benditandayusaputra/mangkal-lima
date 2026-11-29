<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import type { Role } from '#lib/auth/auth-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import ThemeToggle from './ThemeToggle.svelte';

	interface Props {
		readonly signedIn?: boolean;
		readonly role?: Role;
	}

	const { signedIn = false, role }: Props = $props();

	const mapHref = resolve('/(public)/peta');
	const staffAccountHref = resolve('/(account)/akun');
	const vendorHomeHref = resolve('/(vendor)/p');
	const vendorSettingsHref = resolve('/(vendor)/p/atur');
	const signInHref = resolve('/(public)/masuk');
	const vendorsHref = resolve('/(companion)/pendamping');
	const adminHref = resolve('/(admin)/admin');

	const isAdmin = $derived(role === 'ADMIN' || role === 'SUPERADMIN');
	const accountHref = $derived(role === 'VENDOR' ? vendorSettingsHref : staffAccountHref);
	const current = (href: string) =>
		page.url.pathname === href || page.url.pathname.startsWith(`${href}/`) ? 'page' : undefined;

	const link =
		'flex min-h-11 items-center px-2.5 font-bold sm:px-3 no-underline hover:text-brand aria-[current=page]:text-brand aria-[current=page]:underline aria-[current=page]:decoration-2 aria-[current=page]:underline-offset-8 text-ink';
</script>

<header class="sticky top-0 z-40 border-b border-line-soft bg-surface/90 backdrop-blur-md">
	<div class="mx-auto flex min-h-17 max-w-6xl items-center justify-between gap-2 px-5">
		<a
			href={resolve('/(public)')}
			aria-label={t('nav.home')}
			class="flex flex-none items-center gap-2 text-ink no-underline hover:text-ink"
		>
			<img src="/logo-mark.png" alt="" width="40" height="40" class="sm:hidden" />
			<img src="/logo.webp" alt="" width="123" height="40" class="hidden sm:block dark:hidden" />
			<img src="/logo-dark.webp" alt="" width="123" height="40" class="hidden sm:dark:block" />
		</a>
		<div class="flex items-center">
			<nav aria-label={t('nav.main')} class="flex items-center">
				{#if role === 'COMPANION'}
					<a href={vendorsHref} aria-current={current(vendorsHref)} class={link}>
						{t('nav.vendors')}
					</a>
				{:else if role === 'VENDOR'}
					<a
						href={vendorHomeHref}
						aria-current={page.url.pathname === vendorHomeHref ? 'page' : undefined}
						class={link}
					>
						{t('vendor.nav.today')}
					</a>
				{:else if isAdmin}
					<a href={adminHref} aria-current={current(adminHref)} class={link}>{t('nav.admin')}</a>
				{/if}
				<a href={mapHref} aria-current={current(mapHref)} class={link}>{t('nav.map')}</a>
				{#if signedIn}
					<a href={accountHref} aria-current={current(accountHref)} class={link}>
						{t('nav.account')}
					</a>
				{:else}
					<a href={signInHref} aria-current={current(signInHref)} class={link}>
						{t('nav.signIn')}
					</a>
				{/if}
			</nav>
			<ThemeToggle />
		</div>
	</div>
</header>
