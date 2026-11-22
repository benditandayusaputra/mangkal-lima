<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { PendingReport } from './report-queue';
	import { REPORT_LOOK, TONE_BADGE } from './tones';

	interface Props {
		readonly pending: readonly PendingReport[];
	}

	const { pending }: Props = $props();
</script>

{#each pending as item (item.planStopId)}
	{@const look = REPORT_LOOK[item.value]}
	<div class="flex items-center gap-3.5 rounded-[20px] bg-surface p-4 shadow-card">
		<span
			aria-hidden="true"
			class="flex size-12 flex-none items-center justify-center rounded-xl {TONE_BADGE[look.tone]}"
		>
			<Icon name={look.icon} />
		</span>
		<span class="flex flex-col">
			<span class="font-bold">{t('vendor.offline.queued', { value: t(look.label) })}</span>
			<span class="text-lg text-ink-muted">{t('vendor.offline.queuedHint')}</span>
		</span>
	</div>
{/each}
