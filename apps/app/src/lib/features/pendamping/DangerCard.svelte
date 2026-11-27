<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import type { ActionState } from './vendor-detail.svelte';

	interface DangerTexts {
		readonly title: string;
		readonly body: string;
		readonly action: string;
		readonly confirm: string;
		readonly yes: string;
		readonly done: string;
	}

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly texts: DangerTexts;
		readonly status: ActionState;
		readonly onconfirm: () => Promise<void>;
	}

	const { id, icon, texts, status, onconfirm }: Props = $props();

	let confirming = $state(false);

	async function confirm(): Promise<void> {
		await onconfirm();
		confirming = false;
	}

	const button =
		'flex min-h-13 flex-1 items-center justify-center gap-2 rounded-button px-4 font-bold';
</script>

<DetailCard {id} {icon} tone="bg-danger-soft text-danger" title={texts.title}>
	<p>{texts.body}</p>
	{#if confirming}
		<p class="font-bold">{texts.confirm}</p>
		<div class="flex flex-col gap-3 sm:flex-row">
			<button
				type="button"
				class="{button} bg-danger text-on-brand"
				disabled={status === 'busy'}
				onclick={() => void confirm()}
			>
				{texts.yes}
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
			{texts.action}
		</button>
	{/if}
	<div aria-live="polite">
		{#if status === 'done'}
			<p class="font-bold text-success">{texts.done}</p>
		{:else if status === 'failed'}
			<p class="font-bold text-danger">{t('errors.generic')}</p>
		{/if}
	</div>
</DetailCard>
