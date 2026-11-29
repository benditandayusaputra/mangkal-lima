<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly icon: IconName;
		readonly label: string;
		readonly value: string | undefined;
		readonly hint?: string;
	}

	const { icon, label, value, hint }: Props = $props();
</script>

<div class="flex items-center gap-4 rounded-card bg-surface p-4 shadow-card" title={hint}>
	<span
		aria-hidden="true"
		class="flex size-14 flex-none items-center justify-center rounded-2xl bg-brand-soft text-brand"
	>
		<Icon name={icon} size="lg" />
	</span>
	<span class="flex min-w-0 flex-col">
		{#if value === undefined}
			<span class="text-lg leading-tight font-bold text-ink-muted">{t('admin.metrics.none')}</span>
		{:else}
			<span class="text-[2rem] leading-none font-extrabold tracking-tight tabular-nums">
				{value}
			</span>
		{/if}
		<span class="mt-1 line-clamp-2 text-sm leading-snug font-semibold text-ink-muted">{label}</span>
		{#if hint}
			<span class="sr-only">{hint}</span>
		{/if}
	</span>
</div>
