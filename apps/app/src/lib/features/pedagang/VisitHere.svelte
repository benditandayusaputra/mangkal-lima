<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { ActionState } from './history-state.svelte';

	interface Props {
		readonly status: ActionState;
		readonly onconfirm: () => void;
	}

	const { status, onconfirm }: Props = $props();
	let asking = $state(false);

	const big = 'flex min-h-15 w-full items-center justify-center gap-2.5 rounded-button font-bold';
</script>

{#if asking && status !== 'saved'}
	<section
		aria-labelledby="jualan-di-sini"
		class="flex flex-col gap-3 rounded-3xl bg-surface p-5 shadow-card"
	>
		<h2 id="jualan-di-sini" class="text-[23px] font-extrabold">
			{t('vendor.history.visitConfirm')}
		</h2>
		<button
			type="button"
			class="{big} bg-brand text-on-brand"
			disabled={status === 'busy'}
			aria-busy={status === 'busy'}
			onclick={onconfirm}
		>
			<Icon name="locate" />{status === 'busy'
				? t('vendor.settings.locating')
				: t('vendor.history.visitYes')}
		</button>
		<button type="button" class="{big} border border-line" onclick={() => (asking = false)}>
			{t('vendor.history.visitCancel')}
		</button>
		{#if status === 'failed'}
			<p role="alert" class="text-danger">{t('vendor.settings.locationFailed')}</p>
		{/if}
	</section>
{:else}
	<button type="button" class="{big} bg-brand text-on-brand" onclick={() => (asking = true)}>
		<Icon name="pin" />{t('vendor.history.visitHere')}
	</button>
	{#if status === 'saved'}
		<p role="status" class="font-bold text-success">{t('vendor.history.visitSaved')}</p>
	{/if}
{/if}
