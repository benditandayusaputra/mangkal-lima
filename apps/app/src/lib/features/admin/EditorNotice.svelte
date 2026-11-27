<script lang="ts">
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	interface Props {
		readonly saved: boolean;
		readonly removed: boolean;
		readonly failure: MessageKey | undefined;
		readonly savedLabel?: MessageKey;
	}

	const { saved, removed, failure, savedLabel = 'admin.action.saved' }: Props = $props();
</script>

<div role="status" class="empty:hidden">
	{#if saved}
		<p class="font-bold text-success">{t(savedLabel)}</p>
	{:else if removed}
		<p class="font-bold text-success">{t('admin.action.deleted')}</p>
	{/if}
</div>
{#if failure}
	<p role="alert" class="font-bold text-danger">{t(failure)}</p>
{/if}
