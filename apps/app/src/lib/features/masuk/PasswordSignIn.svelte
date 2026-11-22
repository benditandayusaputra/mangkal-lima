<script lang="ts">
	import { login, type SessionUser } from '#lib/auth/auth-api.ts';
	import TextField from '#lib/components/form/TextField.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { signInErrorKey } from './auth-errors';

	interface Props {
		readonly onsignedin: (user: SessionUser) => void;
	}

	const { onsignedin }: Props = $props();
	const EMAIL_MAX = 254;
	const PASSWORD_MAX = 128;

	let email = $state('');
	let password = $state('');
	let busy = $state(false);
	let error = $state<MessageKey>();

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		busy = true;
		error = undefined;
		try {
			onsignedin(await login({ email: email.trim(), password }));
		} catch (failure) {
			error = signInErrorKey(failure);
		} finally {
			busy = false;
		}
	}
</script>

<form class="flex flex-col gap-4" onsubmit={submit}>
	<TextField
		id="masuk-email"
		label={t('auth.email')}
		type="email"
		autocomplete="username"
		maxlength={EMAIL_MAX}
		required
		bind:value={email}
	/>
	<TextField
		id="masuk-sandi"
		label={t('auth.password')}
		type="password"
		autocomplete="current-password"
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
		class="flex min-h-14 items-center justify-center rounded-button bg-brand px-5 font-bold text-on-brand"
	>
		{busy ? t('auth.submitting') : t('auth.submit')}
	</button>
</form>
