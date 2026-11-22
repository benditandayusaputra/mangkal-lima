<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import { FIRST_HOUR, LAST_HOUR, formatHour, spokenHour } from '#lib/time/hours.ts';
	import type { DayType, HeatFilter, ProductType } from './map-api';

	interface Props {
		readonly products: readonly ProductType[];
		readonly dayTypes: readonly DayType[];
		readonly filter: HeatFilter;
		readonly onproduct: (product: ProductType) => void;
		readonly ondaytype: (dayType: DayType) => void;
		readonly onhour: (hour: number) => void;
	}

	const { products, dayTypes, filter, onproduct, ondaytype, onhour }: Props = $props();

	const chip =
		'flex min-h-10 flex-none items-center rounded-pill px-4 text-sm font-bold aria-pressed:bg-brand aria-pressed:text-on-brand';
</script>

<div class="flex flex-col gap-3">
	<div role="group" aria-label={t('map.products')} class="flex gap-1.5 overflow-x-auto pb-1">
		{#each products as product (product)}
			<button
				type="button"
				class="{chip} bg-canvas text-ink"
				aria-pressed={filter.product === product}
				onclick={() => {
					onproduct(product);
				}}
			>
				{t(`product.${product}`)}
			</button>
		{/each}
	</div>
	<div role="group" aria-label={t('map.dayTypes')} class="flex flex-wrap gap-1.5">
		{#each dayTypes as dayType (dayType)}
			<button
				type="button"
				class="{chip} bg-canvas text-ink-muted"
				aria-pressed={filter.dayType === dayType}
				onclick={() => {
					ondaytype(dayType);
				}}
			>
				{t(`dayType.${dayType}`)}
			</button>
		{/each}
	</div>
	<label class="flex items-center gap-3">
		<span class="text-sm font-bold text-ink-muted">{t('map.hour')}</span>
		<span class="w-12 text-base font-extrabold text-brand tabular-nums">
			{formatHour(filter.hour)}
		</span>
		<input
			type="range"
			min={FIRST_HOUR}
			max={LAST_HOUR}
			value={filter.hour}
			aria-valuetext={spokenHour(filter.hour)}
			class="min-h-7 min-w-0 flex-1 accent-brand"
			oninput={(event) => {
				onhour(event.currentTarget.valueAsNumber);
			}}
		/>
	</label>
</div>
