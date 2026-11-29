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

	const field = 'min-h-11 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
	const label = 'flex min-w-0 flex-col gap-1.5 text-sm font-bold';
	const step =
		'flex size-11 items-center justify-center rounded-xl border-[1.5px] border-line bg-surface';
</script>

<form
	aria-label={t('admin.analysis.filters')}
	class="grid items-end gap-4 rounded-card bg-surface p-5 shadow-card md:grid-cols-2 xl:grid-cols-[auto_minmax(0,1fr)_minmax(0,1fr)_auto]"
	onsubmit={apply}
>
	<div class={label}>
		<span id="minggu-label">{t('admin.analysis.week')}</span>
		<div class="flex items-center gap-2" role="group" aria-labelledby="minggu-label">
			<button
				type="button"
				class={step}
				aria-label={t('admin.analysis.prevWeek')}
				onclick={() => void board.moveWeek(-1)}
			>
				<Icon name="chevronLeft" size="md" />
			</button>
			<p
				class="flex min-h-11 min-w-48 flex-1 items-center justify-center rounded-xl bg-canvas px-3 text-center text-base"
				aria-live="polite"
			>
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
	</div>
	<label class={label}>
		{t('admin.analysis.area')}
		<input
			type="text"
			maxlength={AREA_MAX}
			placeholder={t('admin.analysis.areaHint')}
			bind:value={board.area}
			class={field}
		/>
	</label>
	<label class={label}>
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
		class="flex min-h-11 items-center justify-center gap-2 rounded-button bg-brand px-5 font-bold text-on-brand hover:bg-brand-strong"
	>
		<Icon name="check" size="md" />{t('admin.analysis.apply')}
	</button>
</form>
