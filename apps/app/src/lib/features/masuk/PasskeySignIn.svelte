<script lang="ts">
	import { onMount } from 'svelte';
	import type { SessionUser } from '#lib/auth/auth-api.ts';
	import { passkeySupported, signInWithPasskey } from '#lib/auth/passkey.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly onsignedin: (user: SessionUser) => void;
		readonly onlink: () => void;
	}

	const { onsignedin, onlink }: Props = $props();

	type Status = 'checking' | 'unsupported' | 'idle' | 'busy' | 'failed';
	let status = $state<Status>('checking');

	onMount(() => {
		void passkeySupported().then((supported) => (status = supported ? 'idle' : 'unsupported'));
	});

	async function signIn(): Promise<void> {
		status = 'busy';
		try {
			onsignedin(await signInWithPasskey());
		} catch {
			status = 'failed';
		}
	}

	const primary =
		'flex min-h-14 w-full items-center justify-center gap-2.5 rounded-button bg-brand px-5 text-[17px] font-bold text-on-brand shadow-raised';
	const secondary =
		'flex min-h-14 w-full items-center justify-center gap-2.5 rounded-button border-[1.5px] border-line bg-surface px-5 font-bold text-ink';
</script>

{#if status === 'checking'}
	<p class="sr-only" role="status">{t('passkey.checking')}</p>
	<div aria-hidden="true" class="h-14 animate-pulse rounded-button bg-surface shadow-card"></div>
{:else if status === 'unsupported'}
	<p role="status" class="flex items-start gap-3 rounded-card bg-info-soft p-4 text-info">
		<Icon name="fingerprint" class="mt-0.5" />
		<span class="font-bold">{t('passkey.unsupported')}</span>
	</p>
{:else}
	<div class="flex flex-col gap-3">
		<button type="button" class={primary} disabled={status === 'busy'} onclick={signIn}>
			<Icon name="fingerprint" size="lg" />
			{status === 'busy' ? t('passkey.waiting') : t('passkey.signIn')}
		</button>
		{#if status === 'failed'}
			<p role="alert" class="font-bold text-danger">{t('passkey.failed')}</p>
			<div class="flex flex-col gap-3 sm:flex-row">
				<button type="button" class={secondary} onclick={signIn}>
					<Icon name="refresh" />
					{t('passkey.retry')}
				</button>
				<button type="button" class={secondary} onclick={onlink}>
					<Icon name="chat" />
					{t('passkey.sendLink')}
				</button>
			</div>
		{/if}
	</div>
{/if}
