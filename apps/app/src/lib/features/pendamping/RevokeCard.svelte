<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import type { ActionState } from './vendor-detail.svelte';

	interface Props {
		readonly name: string;
		readonly status: ActionState;
		readonly onrevoke: () => Promise<void>;
	}

	const { name, status, onrevoke }: Props = $props();

	let confirming = $state(false);

	async function revoke(): Promise<void> {
		await onrevoke();
		confirming = false;
	}

	const button =
		'flex min-h-13 flex-1 items-center justify-center gap-2 rounded-button px-4 font-bold';
</script>

<DetailCard
	id="cabut-sidik-jari"
	icon="fingerprint"
	tone="bg-danger-soft text-danger"
	title={t('companion.revoke.title', { name })}
>
	<p>{t('companion.revoke.body')}</p>
	{#if confirming}
		<p class="font-bold">{t('companion.revoke.confirm')}</p>
		<div class="flex flex-col gap-3 sm:flex-row">
			<button
				type="button"
				class="{button} bg-danger text-on-brand"
				disabled={status === 'busy'}
				onclick={() => void revoke()}
			>
				{t('companion.revoke.yes')}
			</button>
			<button
				type="button"
				class="{button} border-[1.5px] border-line"
				onclick={() => (confirming = false)}
			>
				{t('companion.revoke.cancel')}
			</button>
		</div>
	{:else}
		<button
			type="button"
			class="{button} border-[1.5px] border-danger text-danger"
			onclick={() => (confirming = true)}
		>
			<Icon name="ban" />
			{t('companion.revoke.action')}
		</button>
	{/if}
	<div aria-live="polite">
		{#if status === 'done'}
			<p class="font-bold text-success">{t('companion.revoke.done')}</p>
		{:else if status === 'failed'}
			<p class="font-bold text-danger">{t('errors.generic')}</p>
		{/if}
	</div>
</DetailCard>
