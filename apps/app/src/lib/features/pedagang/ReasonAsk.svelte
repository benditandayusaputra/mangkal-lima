<script lang="ts">
	import BigChoice from '#lib/components/lansia/BigChoice.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AskBubble from './AskBubble.svelte';
	import { REASON_LOOK } from './tones';
	import type { ReportReason } from './vendor-api';

	interface Props {
		readonly busy: boolean;
		readonly onpick: (reason: ReportReason) => void;
	}

	const { busy, onpick }: Props = $props();

	const FIRST: readonly ReportReason[] = ['SEPI_ORANG', 'BANYAK_SAINGAN'];
	const MORE: readonly ReportReason[] = ['HUJAN', 'DILARANG_ATAU_PUNGUTAN', 'TIDAK_SAMPAI'];

	const FIRST_STEP = 1;
	const LAST_STEP = 2;

	let step = $state<typeof FIRST_STEP | typeof LAST_STEP>(FIRST_STEP);
	const choices = $derived(step === FIRST_STEP ? FIRST : MORE);
</script>

<div aria-hidden="true" class="flex gap-1.5">
	<span class="h-1.5 flex-1 rounded-sm bg-brand-bright"></span>
	<span class="h-1.5 flex-1 rounded-sm {step === LAST_STEP ? 'bg-brand-bright' : 'bg-line'}"></span>
</div>
<AskBubble
	caption={t('vendor.reason.step', { n: step })}
	question={step === FIRST_STEP ? t('vendor.reason.question') : t('vendor.reason.questionMore')}
/>
<div
	role="group"
	aria-label={step === FIRST_STEP ? t('vendor.reason.group') : t('vendor.reason.groupMore')}
	class="flex flex-col gap-3"
>
	{#each choices as reason (reason)}
		{@const look = REASON_LOOK[reason]}
		<BigChoice
			icon={look.icon}
			tone={look.tone}
			title={t(look.label)}
			disabled={busy}
			onclick={() => {
				onpick(reason);
			}}
		/>
	{/each}
	{#if step === FIRST_STEP}
		<BigChoice
			icon="dots"
			tone="neutral"
			title={t('vendor.reason.more')}
			onclick={() => (step = LAST_STEP)}
		/>
	{/if}
</div>
