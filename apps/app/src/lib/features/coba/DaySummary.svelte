<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { daySummary } from './sim-clock';
	import { useSimSession } from './sim-session.svelte';

	interface Props {
		readonly onvendor: () => void;
	}

	const { onvendor }: Props = $props();
	const session = useSimSession();
	const summary = $derived(session.plan ? daySummary(session.plan) : undefined);
</script>

<section
	aria-labelledby="sim-summary"
	class="mt-4 flex flex-col gap-3 rounded-2xl bg-surface p-4 text-center shadow-card"
>
	<span
		aria-hidden="true"
		class="flex size-12 items-center justify-center self-center rounded-2xl bg-success-soft text-success"
	>
		<Icon name="check" size="lg" />
	</span>
	<h2 id="sim-summary" class="text-lg font-bold">{t('coba.summary.title')}</h2>
	{#if summary}
		<p class="text-[15px] leading-relaxed text-ink-muted">
			{t('coba.summary.body', {
				reported: String(summary.reported),
				total: String(summary.total)
			})}
		</p>
	{/if}
	<div class="flex flex-col gap-2">
		<button
			type="button"
			onclick={() => {
				if (session.persona) void session.start(session.persona);
			}}
			class="flex min-h-11 items-center justify-center gap-2 rounded-xl bg-brand px-4 font-bold text-on-brand"
		>
			<Icon name="refresh" size="md" />{t('coba.restart')}
		</button>
		<button
			type="button"
			onclick={onvendor}
			class="flex min-h-11 items-center justify-center gap-2 rounded-xl border-[1.5px] border-line px-4 font-bold text-ink"
		>
			<Icon name="home" size="md" />{t('coba.openVendor')}
		</button>
	</div>
</section>
