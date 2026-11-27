<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import type { HeatCell } from './map-api';
	import { topCells } from './ranking';

	interface Props {
		readonly cells: readonly HeatCell[];
		readonly selected: string | undefined;
		readonly onselect: (cell: string) => void;
	}

	const { cells, selected, onselect }: Props = $props();

	const rows = $derived(topCells(cells));
</script>

<section id="sel-teratas" aria-labelledby="tabel-judul" class="flex flex-col gap-3">
	<h2 id="tabel-judul" class="text-xl font-extrabold tracking-tight">{t('map.table.title')}</h2>
	<table class="w-full border-collapse text-left">
		<caption class="pb-2 text-left text-sm text-ink-muted">{t('map.table.caption')}</caption>
		<thead>
			<tr class="border-b border-line text-sm">
				<th scope="col" class="py-2 pr-3">{t('map.table.rank')}</th>
				<th scope="col" class="py-2 pr-3">{t('map.table.area')}</th>
				<th scope="col" class="py-2 pr-3">{t('map.table.score')}</th>
				<th scope="col" class="py-2">{t('map.table.action')}</th>
			</tr>
		</thead>
		<tbody>
			{#each rows as row, index (row.cell)}
				<tr class="border-b border-line-soft" class:bg-brand-soft={row.cell === selected}>
					<td class="py-2 pr-3 font-bold">{index + 1}</td>
					<td class="py-2 pr-3">{row.kelurahan ?? t('map.table.unknownArea')}</td>
					<td class="py-2 pr-3 tabular-nums">{row.score}</td>
					<td class="py-1">
						<button
							type="button"
							class="min-h-11 rounded-xl px-3 font-bold text-brand underline"
							aria-label={t('map.table.explainLabel', { rank: index + 1 })}
							aria-current={row.cell === selected ? 'true' : undefined}
							onclick={() => {
								onselect(row.cell);
							}}
						>
							{t('map.table.explain')}
						</button>
					</td>
				</tr>
			{/each}
		</tbody>
	</table>
</section>
