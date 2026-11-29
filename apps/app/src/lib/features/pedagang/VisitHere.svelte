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

	$effect(() => {
		if (status === 'saved') asking = false;
	});
</script>

<section
	aria-labelledby="jualan-di-sini"
	class="flex flex-col gap-3 rounded-3xl bg-surface p-5 shadow-card"
>
	<div class="flex items-center gap-3">
		<span
			aria-hidden="true"
			class="flex size-11 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
		>
			<Icon name="pin" />
		</span>
		<h2 id="jualan-di-sini" class="text-[23px] leading-tight font-extrabold">
			{asking ? t('vendor.history.visitConfirm') : t('vendor.history.visitTitle')}
		</h2>
	</div>
	{#if asking}
		<button
			type="button"
			class="{big} bg-brand text-on-brand hover:bg-brand-strong"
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
	{:else}
		<p class="text-ink-muted">{t('vendor.history.visitHint')}</p>
		<button
			type="button"
			class="{big} border-[1.5px] border-brand text-brand hover:bg-brand-soft"
			onclick={() => (asking = true)}
		>
			<Icon name="locate" />{t('vendor.history.visitHere')}
		</button>
	{/if}
</section>
