<script lang="ts">
	import { onMount } from 'svelte';
	import { PasskeyList } from '#lib/auth/passkeys.svelte.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import PasskeyRow from './PasskeyRow.svelte';

	interface Props {
		readonly onadded?: () => void;
	}

	const { onadded }: Props = $props();
	const passkeys = new PasskeyList();

	onMount(() => {
		void passkeys.refresh();
	});

	async function add(): Promise<void> {
		if (await passkeys.add()) onadded?.();
	}
</script>

<section
	aria-labelledby="judul-passkey"
	class="flex flex-col gap-4 rounded-card bg-surface p-5 shadow-card"
>
	<h2 id="judul-passkey" class="text-title">{t('account.passkeys')}</h2>
	{#if passkeys.load === 'loading'}
		<p class="sr-only" role="status">{t('account.passkeys.loading')}</p>
		<div aria-hidden="true" class="h-24 animate-pulse rounded-card bg-canvas"></div>
	{:else if passkeys.load === 'error'}
		<p role="alert" class="text-danger">{t('errors.generic')}</p>
		<button
			type="button"
			class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line font-bold"
			onclick={() => void passkeys.refresh()}
		>
			<Icon name="refresh" />
			{t('action.retry')}
		</button>
	{:else}
		{#if passkeys.items.length === 0}
			<p class="text-ink-muted">{t('account.passkeys.empty')}</p>
		{:else}
			<ul class="flex flex-col gap-3">
				{#each passkeys.items as passkey (passkey.id)}
					<PasskeyRow
						{passkey}
						busy={passkeys.action === 'busy'}
						onrename={(label: string) => passkeys.rename(passkey.id, label)}
						onremove={() => passkeys.remove(passkey.id)}
					/>
				{/each}
			</ul>
		{/if}
		{#if passkeys.action === 'added'}
			<p role="status" class="font-bold text-success">{t('passkey.created')}</p>
		{:else if passkeys.action === 'failed'}
			<p role="alert" class="font-bold text-danger">{t('passkey.failed')}</p>
		{/if}
		{#if passkeys.supported}
			<button
				type="button"
				class="flex min-h-14 items-center justify-center gap-2.5 rounded-button bg-brand px-5 font-bold text-on-brand"
				disabled={passkeys.action === 'busy'}
				onclick={() => void add()}
			>
				<Icon name="plus" />
				{passkeys.action === 'busy' ? t('passkey.waiting') : t('account.passkeys.add')}
			</button>
		{:else}
			<p class="rounded-card bg-info-soft p-4 font-bold text-info">{t('passkey.unsupported')}</p>
		{/if}
	{/if}
</section>
