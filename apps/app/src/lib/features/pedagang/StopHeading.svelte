<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { clockLabel } from './format';
	import type { PlanStop } from './vendor-api';

	interface Props {
		readonly stop: PlanStop;
		readonly large?: boolean;
		readonly id?: string;
	}

	const { stop, large = false, id }: Props = $props();

	const start = $derived(clockLabel(stop.start));
	const end = $derived(clockLabel(stop.end));
</script>

<div class="flex flex-col gap-1">
	<p
		class="flex items-center gap-2 font-extrabold tabular-nums {large
			? 'text-[30px] leading-none'
			: 'text-xl'}"
		aria-label={t('vendor.stop.rangeSpoken', { start, end })}
	>
		<Icon name="clock" size={large ? 'lg' : 'base'} class="text-brand" />
		{t('vendor.stop.range', { start, end })}
	</p>
	<h2
		{id}
		class="leading-tight font-extrabold tracking-tight {large
			? 'text-lansia-title'
			: 'text-[22px]'}"
	>
		{stop.place}
	</h2>
	{#if stop.whereabouts.length > 0}
		<p class="flex items-start gap-1.5 text-ink-muted">
			<Icon name="pin" size="sm" class="mt-1.5" />
			{t('vendor.stop.where', { where: stop.whereabouts.join(', ') })}
		</p>
	{/if}
</div>
