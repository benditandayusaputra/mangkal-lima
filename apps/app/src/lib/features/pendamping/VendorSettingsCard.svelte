<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import type { VendorDetail } from './companion-api';

	interface Props {
		readonly vendor: VendorDetail;
	}

	const { vendor }: Props = $props();

	const rows = $derived([
		{
			label: t('companion.settings.hours'),
			value: t('companion.plan.range', {
				start: clockLabel(vendor.workStart),
				end: clockLabel(vendor.workEnd)
			})
		},
		{
			label: t('companion.settings.reminders'),
			value: t(vendor.remindersEnabled ? 'companion.settings.on' : 'companion.settings.off')
		},
		{
			label: t('companion.settings.trial'),
			value: t(vendor.trialOptIn ? 'companion.settings.trialIn' : 'companion.settings.trialOut')
		},
		{
			label: t('companion.settings.passkey'),
			value: t(vendor.hasPasskey ? 'companion.settings.passkeyYes' : 'companion.settings.passkeyNo')
		}
	]);
</script>

<DetailCard id="pengaturan-pedagang" icon="sliders" title={t('companion.settings.title')}>
	<dl class="flex flex-col">
		{#each rows as row (row.label)}
			<div
				class="flex justify-between gap-4 border-t border-line-soft py-3 first:border-0 first:pt-0"
			>
				<dt class="text-ink-muted">{row.label}</dt>
				<dd class="text-right font-bold">{row.value}</dd>
			</div>
		{/each}
	</dl>
	<a
		href={resolve('/(companion)/pendamping/[id]/ubah', { id: vendor.id })}
		class="flex min-h-12 items-center justify-center gap-2 rounded-button bg-brand-soft px-4 font-bold text-brand"
	>
		<Icon name="sliders" />
		{t('companion.edit.open')}
	</a>
</DetailCard>
