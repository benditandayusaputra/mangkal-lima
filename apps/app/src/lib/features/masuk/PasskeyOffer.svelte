<script lang="ts">
	import { deviceLabel, registerPasskey } from '#lib/auth/passkey.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly onfinish: () => void;
	}

	const { onfinish }: Props = $props();

	type Status = 'idle' | 'busy' | 'created' | 'failed';
	let status = $state<Status>('idle');

	async function create(): Promise<void> {
		status = 'busy';
		try {
			await registerPasskey(deviceLabel(navigator.userAgent));
			status = 'created';
		} catch {
			status = 'failed';
		}
	}

	const big = 'flex min-h-15.5 w-full items-center justify-center gap-2.5 rounded-button font-bold';
</script>

<section
	aria-labelledby="ajakan-sidik-jari"
	class="flex flex-col gap-4 rounded-sheet bg-surface p-5 shadow-card"
>
	<span
		aria-hidden="true"
		class="flex size-14 items-center justify-center rounded-2xl bg-brand-soft text-brand"
	>
		<Icon name="fingerprint" size="lg" />
	</span>
	{#if status === 'created'}
		<h2 id="ajakan-sidik-jari" role="status" class="text-lansia-title leading-tight font-extrabold">
			{t('passkey.created')}
		</h2>
		<button type="button" class="{big} bg-brand text-on-brand" onclick={onfinish}>
			{t('link.openPlan')}
		</button>
	{:else}
		<h2 id="ajakan-sidik-jari" class="text-lansia-title leading-tight font-extrabold">
			{t('link.offer.title')}
		</h2>
		<p>{t('link.offer')}</p>
		{#if status === 'failed'}
			<p role="alert" class="font-bold text-danger">{t('passkey.failed')}</p>
		{/if}
		<button
			type="button"
			class="{big} bg-brand text-on-brand"
			disabled={status === 'busy'}
			onclick={create}
		>
			<Icon name={status === 'failed' ? 'refresh' : 'fingerprint'} />
			{#if status === 'busy'}
				{t('passkey.waiting')}
			{:else}
				{status === 'failed' ? t('passkey.retry') : t('passkey.use')}
			{/if}
		</button>
		<button type="button" class="{big} border-[1.5px] border-line text-ink" onclick={onfinish}>
			{t('passkey.later')}
		</button>
	{/if}
</section>
