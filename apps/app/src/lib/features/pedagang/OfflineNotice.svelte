<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { jakartaClock } from './format';

	interface Props {
		readonly savedAt: number | undefined;
	}

	const { savedAt }: Props = $props();
</script>

<div role="status" class="flex items-center gap-3.5 rounded-[20px] bg-accent-soft p-4">
	<span
		aria-hidden="true"
		class="flex size-12 flex-none items-center justify-center rounded-2xl bg-surface text-accent-text"
	>
		<Icon name="wifiOff" />
	</span>
	<span class="flex flex-col">
		<strong>{t('vendor.offline.title')}</strong>
		{#if savedAt !== undefined}
			<span class="text-lg">{t('vendor.offline.body', { jam: jakartaClock(savedAt) })}</span>
		{/if}
	</span>
</div>
