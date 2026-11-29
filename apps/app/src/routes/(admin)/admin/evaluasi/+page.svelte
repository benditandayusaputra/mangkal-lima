<script lang="ts">
	import { ApiError } from '#lib/api/errors.ts';
	import Icon from '#lib/components/Icon.svelte';
	import AdminCard from '#lib/features/admin/AdminCard.svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import EvaluationUpload from '#lib/features/admin/EvaluationUpload.svelte';
	import { runEvaluation, type EvalRun } from '#lib/features/admin/admin-api.ts';
	import { dateTime, decimal } from '#lib/features/admin/format.ts';
	import { metricRows } from '#lib/features/admin/metric-rows.ts';
	import { t } from '#lib/i18n/messages.ts';

	const PERCENT = 100;

	let runs = $state<EvalRun[]>([]);
	let status = $state<'idle' | 'busy' | 'failed' | 'empty'>('idle');
	const latest = $derived(runs[0]);
	const rows = $derived(latest ? metricRows(latest.metrics) : []);

	async function run(): Promise<void> {
		status = 'busy';
		try {
			runs = [await runEvaluation(), ...runs];
			status = 'idle';
		} catch (error) {
			status = error instanceof ApiError && error.code === 'VALIDATION_FAILED' ? 'empty' : 'failed';
		}
	}
</script>

<svelte:head>
	<title>{t('admin.eval.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.eval.title')} lead={t('admin.eval.lead')}>
	{#snippet action()}
		<button
			type="button"
			disabled={status === 'busy'}
			class="flex min-h-12 items-center gap-2 self-start rounded-button bg-brand px-5 font-bold text-on-brand sm:self-auto"
			onclick={() => void run()}
		>
			<Icon name="refresh" size="md" />
			{status === 'busy' ? t('admin.eval.running') : t('admin.eval.run')}
		</button>
	{/snippet}
</AdminHeading>

<EvaluationUpload />

<AdminCard
	icon="chart"
	id="hasil-evaluasi"
	title={t('admin.eval.results')}
	lead={latest
		? t('admin.eval.model', { version: latest.modelVersion, time: dateTime(latest.createdAt) })
		: undefined}
>
	<div aria-live="polite">
		{#if status === 'failed'}
			<p class="font-bold text-danger">{t('errors.generic')}</p>
		{:else if status === 'empty'}
			<p class="font-bold text-danger">{t('admin.eval.needInterviews')}</p>
		{/if}
	</div>
	{#if latest === undefined}
		<p class="text-ink-muted">{t('admin.eval.none')}</p>
	{:else}
		<figure class="m-0 flex flex-col gap-2.5" aria-hidden="true">
			{#each rows.filter((row) => !row.count) as row (row.key)}
				<div class="grid grid-cols-[minmax(0,12rem)_1fr] items-center gap-3 text-sm">
					<span class="truncate">{row.label}</span>
					<span class="h-4 rounded-pill bg-canvas">
						<span class="block h-full rounded-pill bg-brand" style:width="{row.share * PERCENT}%"
						></span>
					</span>
				</div>
			{/each}
		</figure>
		<table class="w-full text-left text-sm">
			<caption class="sr-only">{t('admin.eval.chart')}</caption>
			<thead class="text-ink-muted">
				<tr>
					<th scope="col" class="py-2 pr-3">{t('admin.eval.metric')}</th>
					<th scope="col" class="py-2 text-right">{t('admin.eval.value')}</th>
				</tr>
			</thead>
			<tbody>
				{#each rows as row (row.key)}
					<tr class="border-t border-line-soft">
						<th scope="row" class="py-2 pr-3 font-bold">{row.label}</th>
						<td class="py-2 text-right tabular-nums">
							{row.count ? String(row.value) : decimal(row.value)}
						</td>
					</tr>
				{/each}
			</tbody>
		</table>
	{/if}
</AdminCard>
