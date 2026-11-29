<script lang="ts">
	import { tick } from 'svelte';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import type { SessionUser } from '#lib/auth/auth-api.ts';
	import { returnTo } from '#lib/auth/return-to.ts';
	import { homeFor } from '#lib/auth/roles.ts';
	import { viewer } from '#lib/auth/viewer.svelte.ts';
	import Icon from '#lib/components/Icon.svelte';
	import Disclosure from '#lib/components/form/Disclosure.svelte';
	import DemoSignIn from '#lib/features/masuk/DemoSignIn.svelte';
	import PasskeySignIn from '#lib/features/masuk/PasskeySignIn.svelte';
	import PasswordSignIn from '#lib/features/masuk/PasswordSignIn.svelte';
	import { t } from '#lib/i18n/messages.ts';

	let linkOpen = $state(false);

	async function signedIn(user: SessionUser): Promise<void> {
		viewer.remember(user);
		await goto(resolve(returnTo(page.url) ?? homeFor(user)));
	}

	async function showLink(): Promise<void> {
		linkOpen = true;
		await tick();
		document.querySelector<HTMLElement>('#tautan summary')?.focus();
	}
</script>

<svelte:head>
	<title>{t('auth.signIn.title')} | {t('app.name')}</title>
</svelte:head>

<div class="mx-auto flex max-w-md flex-col gap-6 px-5 pt-10 pb-16 lg:pt-16 lg:pb-24">
	<div class="flex flex-col gap-3">
		<h1 class="text-heading">{t('auth.signIn.title')}</h1>
		<p class="text-lead text-ink-muted">{t('auth.signIn.lead')}</p>
	</div>

	<DemoSignIn onsignedin={(user: SessionUser) => void signedIn(user)} />

	<PasskeySignIn
		onsignedin={(user: SessionUser) => void signedIn(user)}
		onlink={() => void showLink()}
	/>

	<p class="flex items-center gap-3 text-sm text-ink-muted" aria-hidden="true">
		<span class="h-px flex-1 bg-line"></span>
		{t('auth.or')}
		<span class="h-px flex-1 bg-line"></span>
	</p>

	<div class="flex flex-col gap-3">
		<Disclosure id="tautan" icon="chat" summary={t('passkey.sendLink')} bind:open={linkOpen}>
			<p>{t('auth.link.body')}</p>
			<p class="text-ink-muted">{t('auth.link.help')}</p>
		</Disclosure>
		<Disclosure id="email" icon="mail" summary={t('auth.password.toggle')}>
			<PasswordSignIn onsignedin={(user: SessionUser) => void signedIn(user)} />
		</Disclosure>
	</div>

	<section aria-labelledby="belum-terdaftar" class="flex flex-col gap-2 border-t border-line pt-6">
		<h2 id="belum-terdaftar" class="text-title">{t('auth.register.prompt')}</h2>
		<p class="text-ink-muted">{t('auth.register.vendorNote')}</p>
		<a
			href={resolve('/(public)/daftar')}
			class="flex min-h-12 items-center gap-2 font-bold text-brand"
		>
			{t('auth.register.link')}
			<Icon name="chevronRight" size="md" />
		</a>
	</section>
</div>
