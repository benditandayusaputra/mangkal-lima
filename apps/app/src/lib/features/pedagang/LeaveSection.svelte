<script lang="ts">
	import AcknowledgeCheck from '#lib/components/form/AcknowledgeCheck.svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { SaveState } from './settings-state.svelte';

	interface Props {
		readonly save: SaveState;
		readonly onleave: () => void;
	}

	const { save, onleave }: Props = $props();

	let dialog = $state<HTMLDialogElement>();
	let understood = $state(false);

	function open(): void {
		understood = false;
		dialog?.showModal();
	}
	const big = 'flex min-h-15.5 w-full items-center justify-center rounded-button font-bold';
</script>

<button
	type="button"
	class="flex min-h-18 items-center gap-3.5 rounded-[20px] bg-surface p-4 text-left font-bold text-danger shadow-card"
	onclick={open}
>
	<span
		aria-hidden="true"
		class="flex size-11 items-center justify-center rounded-xl bg-danger-soft"
	>
		<Icon name="logout" />
	</span>
	{t('vendor.settings.leave')}
</button>

<dialog
	bind:this={dialog}
	aria-labelledby="judul-berhenti"
	class="m-0 mt-auto w-full max-w-none rounded-t-[30px] bg-surface p-5 pb-8 text-lansia text-ink backdrop:bg-black/60"
>
	<div class="mx-auto flex max-w-md flex-col gap-4">
		{#if save === 'saved'}
			<h2 id="judul-berhenti" role="status" class="text-lansia-title font-extrabold">
				{t('vendor.settings.leaveDone')}
			</h2>
		{:else}
			<h2 id="judul-berhenti" class="text-lansia-title font-extrabold">
				{t('vendor.settings.leaveTitle')}
			</h2>
			<p>{t('vendor.settings.leaveBody')}</p>
			<AcknowledgeCheck
				id="paham-berhenti"
				label={t('vendor.settings.leaveAcknowledge')}
				large
				bind:checked={understood}
			/>
			<button
				type="button"
				class="{big} bg-danger text-on-brand disabled:opacity-50"
				disabled={!understood || save === 'busy'}
				onclick={onleave}
			>
				{t('vendor.settings.leaveYes')}
			</button>
			{#if save === 'failed'}
				<p role="alert" class="text-danger">{t('errors.generic')}</p>
			{/if}
		{/if}
		<button type="button" class="{big} border border-line" onclick={() => dialog?.close()}>
			{save === 'saved' ? t('vendor.sheet.close') : t('vendor.sheet.cancel')}
		</button>
	</div>
</dialog>
