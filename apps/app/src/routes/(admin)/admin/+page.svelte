<script lang="ts">
	import { onMount } from 'svelte';
	import AdminCard from '#lib/features/admin/AdminCard.svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import JobRunner from '#lib/features/admin/JobRunner.svelte';
	import LoadBlock from '#lib/features/admin/LoadBlock.svelte';
	import ReplanForm from '#lib/features/admin/ReplanForm.svelte';
	import StatCard from '#lib/features/admin/StatCard.svelte';
	import { fetchMetrics, type AdminMetrics } from '#lib/features/admin/admin-api.ts';
	import { dateTime, decimal } from '#lib/features/admin/format.ts';
	import type { PagedLoad } from '#lib/features/admin/paged.svelte.ts';
	import { messageOr, t } from '#lib/i18n/messages.ts';

	let metrics = $state<AdminMetrics>();
	let load = $state<PagedLoad>('loading');

	async function refresh(): Promise<void> {
		load = 'loading';
		try {
			metrics = await fetchMetrics();
			load = 'ready';
		} catch {
			load = 'error';
		}
	}

	onMount(() => {
		void refresh();
	});

	const metric = (value: number | null | undefined) =>
		value === undefined || value === null ? t('admin.metrics.none') : decimal(value);
</script>

<svelte:head>
	<title>{t('admin.home.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.home.title')} lead={t('admin.home.lead')} />

<LoadBlock {load} empty={false} onretry={() => void refresh()}>
	{#if metrics}
		<div class="grid grid-cols-2 gap-3 xl:grid-cols-5">
			<StatCard
				icon="users"
				label={t('admin.metrics.activeVendors')}
				value={String(metrics.activeVendors)}
			/>
			<StatCard
				icon="send"
				label={t('admin.metrics.messages')}
				value={String(metrics.messagesSentToday)}
			/>
			<StatCard
				icon="clipboard"
				label={t('admin.metrics.reports')}
				value={String(metrics.reportsToday)}
			/>
			<StatCard icon="up" label={t('admin.metrics.m1')} value={metric(metrics.latestM1)} />
			<StatCard icon="sparkle" label={t('admin.metrics.m2')} value={metric(metrics.latestM2)} />
		</div>
		<AdminCard id="pekerjaan" title={t('admin.jobs.title')}>
			<div class="overflow-x-auto">
				<table class="w-full text-left">
					<thead class="text-sm text-ink-muted">
						<tr>
							<th scope="col" class="py-2 pr-4">{t('admin.jobs.name')}</th>
							<th scope="col" class="py-2 pr-4">{t('admin.jobs.status')}</th>
							<th scope="col" class="py-2">{t('admin.jobs.lastRun')}</th>
						</tr>
					</thead>
					<tbody>
						{#each metrics.jobs as job (job.name)}
							<tr class="border-t border-line-soft">
								<th scope="row" class="py-2.5 pr-4 font-bold">
									{messageOr(`admin.jobs.name.${job.name}`, job.name)}
								</th>
								<td class="py-2.5 pr-4">
									{messageOr(`admin.jobs.status.${job.status}`, job.status)}
								</td>
								<td class="py-2.5 tabular-nums">
									{job.lastRunAt ? dateTime(job.lastRunAt) : t('admin.jobs.never')}
								</td>
							</tr>
						{/each}
					</tbody>
				</table>
			</div>
		</AdminCard>
	{/if}
</LoadBlock>

<JobRunner onstarted={() => void refresh()} />
<ReplanForm />
