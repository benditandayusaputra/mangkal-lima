<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import LoadBlock from './LoadBlock.svelte';
	import Pager from './Pager.svelte';
	import { analysisCsvUrl } from './admin-api';
	import type { AnalysisState } from './analysis-state.svelte';
	import { dateTime, shortDate } from './format';

	interface Props {
		readonly board: AnalysisState;
	}

	const { board }: Props = $props();
	const list = $derived(board.reports);
</script>

<AdminCard icon="download" id="snapshot" title={t('admin.analysis.snapshots')}>
	{#snippet aside()}
		<button
			type="button"
			disabled={board.snapshot === 'busy'}
			class="flex min-h-11 items-center gap-2 rounded-button bg-brand px-4 font-bold text-on-brand"
			onclick={() => void board.makeSnapshot()}
		>
			<Icon name="clipboard" size="md" />
			{t('admin.analysis.snapshot')}
		</button>
	{/snippet}
	<div aria-live="polite">
		{#if board.snapshot === 'done'}
			<p class="font-bold text-success">{t('admin.analysis.snapshotDone')}</p>
		{:else if board.snapshot === 'failed'}
			<p class="font-bold text-danger">{t('errors.generic')}</p>
		{/if}
	</div>
	<LoadBlock load={list.load} empty={list.items.length === 0} onretry={() => void list.refresh()}>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.period')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.model')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.created')}</th>
						<th scope="col" class="py-2"><span class="sr-only">{t('admin.analysis.csv')}</span></th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as report (report.id)}
						{@const period = {
							from: shortDate(report.periodStart),
							to: shortDate(report.periodEnd)
						}}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">{t('admin.analysis.range', period)}</th>
							<td class="py-2.5 pr-3">{report.modelVersion}</td>
							<td class="py-2.5 pr-3 tabular-nums">{dateTime(report.createdAt)}</td>
							<td class="py-2.5">
								<a
									href={analysisCsvUrl(report.id)}
									download
									rel="external"
									aria-label={t('admin.analysis.csvFor', period)}
									class="flex min-h-10 items-center gap-1.5 font-bold text-brand"
								>
									<Icon name="clipboard" size="sm" />
									{t('admin.analysis.csv')}
								</a>
							</td>
						</tr>
					{/each}
				</tbody>
			</table>
		</div>
	</LoadBlock>
	<Pager {list} />
</AdminCard>
