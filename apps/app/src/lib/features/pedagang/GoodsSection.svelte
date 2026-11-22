<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import SettingsCard from './SettingsCard.svelte';
	import type { SaveState } from './settings-state.svelte';
	import type { ProductType, SettingsUpdate, VehicleType, VendorSettings } from './vendor-api';

	interface Props {
		readonly settings: VendorSettings;
		readonly save: SaveState;
		readonly onsave: (update: SettingsUpdate) => Promise<boolean>;
	}

	const { settings, save, onsave }: Props = $props();

	const PRODUCTS: readonly ProductType[] = [
		'KOPI',
		'MINUMAN',
		'JAJANAN',
		'MAKANAN_BERAT',
		'BUAH',
		'LAINNYA'
	];
	const VEHICLES: readonly VehicleType[] = ['GEROBAK', 'SEPEDA', 'MOTOR'];

	let editing = $state(false);
	let product = $state<ProductType>('KOPI');
	let vehicle = $state<VehicleType>('SEPEDA');

	function edit(): void {
		product = settings.product;
		vehicle = settings.vehicle;
		editing = true;
	}

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (await onsave({ product, vehicle })) editing = false;
	}

	const big = 'flex min-h-14.5 flex-1 items-center justify-center rounded-button font-bold';
	const option =
		'flex min-h-14 items-center gap-3 rounded-xl border border-line px-3 font-bold has-checked:border-brand has-checked:bg-brand-soft';
</script>

<SettingsCard id="dagangan" icon="store" tone="accent" title={t('vendor.settings.goods')} {save}>
	{#if editing}
		<form class="flex flex-col gap-4" onsubmit={(event) => void submit(event)}>
			<fieldset class="flex flex-col gap-2">
				<legend class="mb-2 font-bold">{t('vendor.settings.product')}</legend>
				{#each PRODUCTS as item (item)}
					<label class={option}>
						<input
							type="radio"
							name="product"
							value={item}
							bind:group={product}
							class="size-6 accent-brand"
						/>
						{t(`product.${item}`)}
					</label>
				{/each}
			</fieldset>
			<fieldset class="flex flex-col gap-2">
				<legend class="mb-2 font-bold">{t('vendor.settings.vehicle')}</legend>
				{#each VEHICLES as item (item)}
					<label class={option}>
						<input
							type="radio"
							name="vehicle"
							value={item}
							bind:group={vehicle}
							class="size-6 accent-brand"
						/>
						{t(`vehicle.${item}`)}
					</label>
				{/each}
			</fieldset>
			<div class="flex gap-3">
				<button type="submit" class="{big} bg-brand text-on-brand" disabled={save === 'busy'}>
					{t('vendor.settings.save')}
				</button>
				<button type="button" class="{big} border border-line" onclick={() => (editing = false)}>
					{t('vendor.settings.cancel')}
				</button>
			</div>
		</form>
	{:else}
		<dl class="grid grid-cols-2 gap-3">
			<div>
				<dt class="text-lg text-ink-muted">{t('vendor.settings.product')}</dt>
				<dd class="font-extrabold">{t(`product.${settings.product}`)}</dd>
			</div>
			<div>
				<dt class="text-lg text-ink-muted">{t('vendor.settings.vehicle')}</dt>
				<dd class="font-extrabold">{t(`vehicle.${settings.vehicle}`)}</dd>
			</div>
		</dl>
		<button type="button" class="{big} bg-brand-soft text-brand" onclick={edit}>
			{t('vendor.settings.editGoods')}
		</button>
	{/if}
</SettingsCard>
