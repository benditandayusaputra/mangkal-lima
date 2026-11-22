<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { VendorSummary } from './companion-api';
	import { statusLook } from './vendor-status';

	interface Props {
		readonly vendor: VendorSummary;
	}

	const { vendor }: Props = $props();
	const status = $derived(statusLook(vendor.todayStatus));
</script>

<li>
	<a
		href={resolve('/(companion)/pendamping/[id]', { id: vendor.id })}
		class="flex items-center gap-4 rounded-card bg-surface p-4 text-ink no-underline shadow-card hover:text-ink"
	>
		<span
			aria-hidden="true"
			class="flex size-12 flex-none items-center justify-center rounded-2xl bg-brand-soft text-lg font-extrabold text-brand"
		>
			{(vendor.nickname.split(' ').at(-1) ?? vendor.nickname).charAt(0)}
		</span>
		<span class="flex min-w-0 flex-1 flex-col gap-1">
			<span class="text-title">{vendor.nickname}</span>
			<span class="text-ink-muted">
				{t('companion.vendorMeta', {
					product: t(`product.${vendor.product}`),
					vehicle: t(`vehicle.${vendor.vehicle}`).toLowerCase()
				})}
			</span>
			<span class="flex flex-wrap gap-2 pt-1 text-sm font-bold">
				<span class="flex items-center gap-1.5 rounded-pill px-2.5 py-1 {status.className}">
					<Icon name={status.icon} size="sm" />
					{t(status.label)}
				</span>
				{#if !vendor.hasPasskey}
					<span
						class="flex items-center gap-1.5 rounded-pill bg-canvas px-2.5 py-1 text-ink-subtle"
					>
						<Icon name="fingerprint" size="sm" />
						{t('companion.passkey.no')}
					</span>
				{/if}
			</span>
		</span>
		<Icon name="chevronRight" class="text-ink-muted" />
	</a>
</li>
