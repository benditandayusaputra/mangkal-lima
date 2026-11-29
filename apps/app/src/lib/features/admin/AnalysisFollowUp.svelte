<script lang="ts">
	import { fullDate } from '#lib/features/pedagang/format.ts';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import LoadBlock from './LoadBlock.svelte';
	import Pager from './Pager.svelte';
	import type { AnalysisState } from './analysis-state.svelte';
	import { dateTime } from './format';

	interface Props {
		readonly board: AnalysisState;
	}

	const { board }: Props = $props();
	const list = $derived(board.actions);
</script>

<AdminCard icon="check" id="tindak-lanjut" title={t('admin.analysis.actions')}>
	<LoadBlock
		load={list.load}
		empty={list.items.length === 0}
		emptyText={t('admin.analysis.actionsEmpty')}
		onretry={() => void list.refresh()}
	>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.stop')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.action.actions')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.analysis.created')}</th>
						<th scope="col" class="py-2">
							<span class="sr-only">{t('admin.analysis.revoke')}</span>
						</th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as item (item.id)}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">{board.labelOf(item.stopPointId)}</th>
							<td class="py-2.5 pr-3">{t(`admin.analysis.action.${item.action}`)}</td>
							<td class="py-2.5 pr-3 tabular-nums">{dateTime(item.createdAt)}</td>
							<td class="py-2.5">
								{#if item.revokedAt}
									<span class="text-ink-muted">
										{t('admin.analysis.revoked', { date: fullDate(item.revokedAt) })}
									</span>
								{:else}
									<button
										type="button"
										class="flex min-h-10 items-center rounded-button border-[1.5px] border-line px-3 font-bold"
										onclick={() => void board.revoke(item.id)}
									>
										{t('admin.analysis.revoke')}
									</button>
								{/if}
							</td>
						</tr>
					{/each}
				</tbody>
			</table>
		</div>
	</LoadBlock>
	<Pager {list} />
</AdminCard>
