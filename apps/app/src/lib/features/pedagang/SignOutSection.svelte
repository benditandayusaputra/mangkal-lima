<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { signOut } from '#lib/auth/sign-out.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	let status = $state<'idle' | 'busy' | 'failed'>('idle');

	async function leave(): Promise<void> {
		status = 'busy';
		try {
			await signOut();
			await goto(resolve('/(public)/masuk'), { replaceState: true, invalidateAll: true });
		} catch {
			status = 'failed';
		}
	}
</script>

<div class="flex flex-col gap-2">
	<button
		type="button"
		class="flex min-h-18 items-center gap-3.5 rounded-[20px] bg-surface p-4 text-left font-bold shadow-card"
		aria-describedby="keluar-hint"
		disabled={status === 'busy'}
		onclick={() => void leave()}
	>
		<span
			aria-hidden="true"
			class="flex size-11 flex-none items-center justify-center rounded-xl bg-canvas text-ink-subtle"
		>
			<Icon name="logout" />
		</span>
		{status === 'busy' ? t('account.signingOut') : t('vendor.settings.signOut')}
	</button>
	<p id="keluar-hint" class="px-1 text-ink-subtle">{t('vendor.settings.signOutHint')}</p>
	{#if status === 'failed'}
		<p role="alert" class="text-danger">{t('errors.generic')}</p>
	{/if}
</div>
