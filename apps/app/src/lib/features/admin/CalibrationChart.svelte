<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import type { CalibrationRow } from './analysis-state.svelte';
	import { decimal, percent } from './format';

	interface Props {
		readonly rows: readonly CalibrationRow[];
	}

	const { rows }: Props = $props();
	const PERCENT = 100;
	const SEGMENTS = [
		{ key: 'ramai', label: 'report.RAMAI', className: 'bg-success' },
		{ key: 'biasa', label: 'report.BIASA', className: 'bg-info' },
		{ key: 'sepi', label: 'report.SEPI', className: 'bg-danger' }
	] as const;
</script>

<AdminCard
	icon="chart"
	id="kalibrasi"
	title={t('admin.analysis.calibration')}
	lead={t('admin.analysis.calibrationLead')}
>
	{#if rows.length === 0}
		<p class="text-ink-muted">{t('admin.analysis.noData')}</p>
	{:else}
		<ul class="flex flex-wrap gap-4 text-sm" aria-hidden="true">
			{#each SEGMENTS as segment (segment.key)}
				<li class="flex items-center gap-2">
					<span class="size-3 rounded-sm {segment.className}"></span>
					{t(segment.label)}
				</li>
			{/each}
		</ul>
		<div class="flex flex-col gap-2" aria-hidden="true">
			{#each rows as row (row.decile)}
				<div class="grid grid-cols-[4.5rem_1fr] items-center gap-3 text-sm">
					<span class="text-ink-muted">{t('admin.analysis.decile', { decile: row.decile })}</span>
					<span class="flex h-5 overflow-hidden rounded-md bg-canvas">
						{#each SEGMENTS as segment (segment.key)}
							<span class="h-full {segment.className}" style:width="{row[segment.key] * PERCENT}%"
							></span>
						{/each}
					</span>
				</div>
			{/each}
		</div>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<caption class="sr-only">{t('admin.analysis.calibration')}</caption>
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.decileCol')}</th>
						<th scope="col" class="py-2 pr-3 text-right">{t('admin.analysis.meanScore')}</th>
						<th scope="col" class="py-2 pr-3 text-right">{t('admin.analysis.reportsCol')}</th>
						{#each SEGMENTS as segment (segment.key)}
							<th scope="col" class="py-2 pr-3 text-right">{t(segment.label)}</th>
						{/each}
					</tr>
				</thead>
				<tbody>
					{#each rows as row (row.decile)}
						<tr class="border-t border-line-soft tabular-nums">
							<th scope="row" class="py-2 pr-3">{row.decile}</th>
							<td class="py-2 pr-3 text-right">{decimal(row.meanScore)}</td>
							<td class="py-2 pr-3 text-right">{row.reports}</td>
							{#each SEGMENTS as segment (segment.key)}
								<td class="py-2 pr-3 text-right">{percent(row[segment.key])}</td>
							{/each}
						</tr>
					{/each}
				</tbody>
			</table>
		</div>
	{/if}
</AdminCard>
