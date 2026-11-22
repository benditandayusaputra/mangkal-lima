<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { PRODUCTS } from '#lib/features/pedagang/vendor-api.ts';
	import { t } from '#lib/i18n/messages.ts';
	import type { AnalysisState } from './analysis-state.svelte';
	import { shortDate } from './format';

	interface Props {
		readonly board: AnalysisState;
	}

	const { board }: Props = $props();
	const AREA_MAX = 80;

	function apply(event: SubmitEvent): void {
		event.preventDefault();
		void board.refresh();
	}

	const field = 'min-h-11 rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
	const step =
		'flex size-11 items-center justify-center rounded-xl border-[1.5px] border-line bg-surface';
</script>

<form
	aria-label={t('admin.analysis.filters')}
	class="flex flex-wrap items-end gap-3 rounded-card bg-surface p-4 shadow-card"
	onsubmit={apply}
>
	<div class="flex items-center gap-2">
		<button
			type="button"
			class={step}
			aria-label={t('admin.analysis.prevWeek')}
			onclick={() => void board.moveWeek(-1)}
		>
			<Icon name="chevronLeft" size="md" />
		</button>
		<p class="min-w-44 text-center font-bold" aria-live="polite">
			{t('admin.analysis.range', {
				from: shortDate(board.week.from),
				to: shortDate(board.week.to)
			})}
		</p>
		<button
			type="button"
			class={step}
			aria-label={t('admin.analysis.nextWeek')}
			onclick={() => void board.moveWeek(1)}
		>
			<Icon name="chevronRight" size="md" />
		</button>
	</div>
	<label class="flex flex-col gap-1 text-sm font-bold">
		{t('admin.analysis.area')}
		<input
			type="text"
			maxlength={AREA_MAX}
			placeholder={t('admin.analysis.areaHint')}
			bind:value={board.area}
			class={field}
		/>
	</label>
	<label class="flex flex-col gap-1 text-sm font-bold">
		{t('admin.analysis.product')}
		<select bind:value={board.product} class={field}>
			<option value="">{t('admin.analysis.allProducts')}</option>
			{#each PRODUCTS as product (product)}
				<option value={product}>{t(`product.${product}`)}</option>
			{/each}
		</select>
	</label>
	<button
		type="submit"
		class="flex min-h-11 items-center rounded-button bg-brand px-5 font-bold text-on-brand"
	>
		{t('admin.analysis.apply')}
	</button>
</form>
