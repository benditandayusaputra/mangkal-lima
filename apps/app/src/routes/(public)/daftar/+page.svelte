<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { register } from '#lib/auth/auth-api.ts';
	import { homeFor } from '#lib/auth/roles.ts';
	import { viewer } from '#lib/auth/viewer.svelte.ts';
	import TextField from '#lib/components/form/TextField.svelte';
	import { registerErrorKey } from '#lib/features/masuk/auth-errors.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	const NAME_MAX = 80;
	const EMAIL_MAX = 254;
	const PASSWORD_MIN = 10;
	const PASSWORD_MAX = 128;

	let displayName = $state('');
	let email = $state('');
	let password = $state('');
	let busy = $state(false);
	let error = $state<MessageKey>();

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		busy = true;
		error = undefined;
		try {
			const user = await register({
				displayName: displayName.trim(),
				email: email.trim(),
				password
			});
			viewer.remember(user);
			await goto(resolve(homeFor(user)));
		} catch (failure) {
			error = registerErrorKey(failure);
		} finally {
			busy = false;
		}
	}
</script>

<svelte:head>
	<title>{t('auth.register.title')} | {t('app.name')}</title>
</svelte:head>

<div class="mx-auto flex max-w-md flex-col gap-6 px-5 pt-10 pb-16 lg:pt-16 lg:pb-24">
	<div class="flex flex-col gap-3">
		<h1 class="text-heading">{t('auth.register.title')}</h1>
		<p class="text-lead text-ink-muted">{t('auth.register.lead')}</p>
	</div>

	<form class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card" onsubmit={submit}>
		<TextField
			id="daftar-nama"
			label={t('auth.name')}
			autocomplete="name"
			maxlength={NAME_MAX}
			required
			bind:value={displayName}
		/>
		<TextField
			id="daftar-email"
			label={t('auth.email')}
			type="email"
			autocomplete="email"
			maxlength={EMAIL_MAX}
			required
			bind:value={email}
		/>
		<TextField
			id="daftar-sandi"
			label={t('auth.password')}
			hint={t('auth.passwordHint')}
			type="password"
			autocomplete="new-password"
			minlength={PASSWORD_MIN}
			maxlength={PASSWORD_MAX}
			required
			bind:value={password}
		/>
		{#if error}
			<p role="alert" class="font-bold text-danger">{t(error)}</p>
		{/if}
		<button
			type="submit"
			disabled={busy}
			class="flex min-h-14 items-center justify-center rounded-button bg-brand px-5 text-[17px] font-bold text-on-brand shadow-raised"
		>
			{busy ? t('auth.register.submitting') : t('auth.register.submit')}
		</button>
	</form>

	<p class="text-ink-muted">
		{t('auth.register.haveAccount')}
		<a href={resolve('/(public)/masuk')} class="font-bold text-brand">{t('auth.submit')}</a>
	</p>
</div>
