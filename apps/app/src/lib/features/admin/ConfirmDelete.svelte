<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly label: string;
		readonly ondelete: () => Promise<void>;
	}

	const { label, ondelete }: Props = $props();

	let confirming = $state(false);
	let busy = $state(false);

	async function remove(): Promise<void> {
		busy = true;
		await ondelete();
		busy = false;
		confirming = false;
	}

	const small =
		'flex min-h-10 items-center gap-1.5 rounded-button border-[1.5px] px-3 text-sm font-bold';
</script>

{#if confirming}
	<span class="flex gap-1.5">
		<button
			type="button"
			class="{small} border-danger bg-danger text-on-brand"
			disabled={busy}
			onclick={() => void remove()}
		>
			{t('admin.action.yesDelete')}
		</button>
		<button type="button" class="{small} border-line" onclick={() => (confirming = false)}>
			{t('admin.action.cancel')}
		</button>
	</span>
{:else}
	<button
		type="button"
		class="{small} border-line text-danger"
		aria-label="{t('admin.action.delete')} {label}"
		onclick={() => (confirming = true)}
	>
		<Icon name="trash" size="sm" />
		{t('admin.action.delete')}
	</button>
{/if}
