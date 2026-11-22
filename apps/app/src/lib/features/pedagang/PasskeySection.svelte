<script lang="ts">
	import { onMount } from 'svelte';
	import { PasskeyList } from '#lib/auth/passkeys.svelte.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import SettingsCard from './SettingsCard.svelte';

	const passkeys = new PasskeyList();
	let removing = $state<string>();

	onMount(() => {
		void passkeys.refresh();
	});

	async function remove(id: string): Promise<void> {
		if (await passkeys.remove(id)) removing = undefined;
	}

	const big = 'flex min-h-14.5 w-full items-center justify-center gap-2.5 rounded-button font-bold';
</script>

<SettingsCard
	id="sidik-jari"
	icon="fingerprint"
	tone="success"
	title={t('passkey.signIn')}
	save="idle"
>
	{#if passkeys.load === 'loading'}
		<p class="sr-only" role="status">{t('account.passkeys.loading')}</p>
		<div aria-hidden="true" class="h-14 animate-pulse rounded-button bg-canvas"></div>
	{:else if passkeys.load === 'error'}
		<p role="alert" class="text-danger">{t('errors.generic')}</p>
	{:else}
		{#each passkeys.items as passkey (passkey.id)}
			<p>{t('vendor.settings.passkeyOn', { label: passkey.label })}</p>
			{#if removing === passkey.id}
				<button
					type="button"
					class="{big} bg-danger text-on-brand"
					disabled={passkeys.action === 'busy'}
					onclick={() => void remove(passkey.id)}
				>
					{t('account.passkeys.removeYes')}
				</button>
				<button
					type="button"
					class="{big} border border-line"
					onclick={() => (removing = undefined)}
				>
					{t('account.passkeys.cancel')}
				</button>
			{:else}
				<button
					type="button"
					class="{big} border border-line text-danger"
					onclick={() => (removing = passkey.id)}
				>
					<Icon name="trash" />
					{t('vendor.settings.passkeyRemove')}
				</button>
			{/if}
		{:else}
			<p class="text-ink-subtle">{t('vendor.settings.passkeyHint')}</p>
			{#if passkeys.supported}
				<button
					type="button"
					class="{big} bg-brand text-on-brand"
					disabled={passkeys.action === 'busy'}
					onclick={() => void passkeys.add()}
				>
					<Icon name="fingerprint" />
					{passkeys.action === 'busy' ? t('passkey.waiting') : t('passkey.use')}
				</button>
			{:else}
				<p class="font-bold">{t('passkey.unsupported')}</p>
			{/if}
		{/each}
		<div aria-live="polite">
			{#if passkeys.action === 'added'}
				<p class="font-bold text-success">{t('passkey.created')}</p>
			{:else if passkeys.action === 'failed'}
				<p class="font-bold text-danger">{t('passkey.failed')}</p>
			{/if}
		</div>
	{/if}
</SettingsCard>
