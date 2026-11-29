<script lang="ts">
	import { onMount } from 'svelte';
	import AdminCard from '#lib/features/admin/AdminCard.svelte';
	import CardSkeleton from '#lib/features/admin/CardSkeleton.svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import JobRunner from '#lib/features/admin/JobRunner.svelte';
	import LoadBlock from '#lib/features/admin/LoadBlock.svelte';
	import ReplanForm from '#lib/features/admin/ReplanForm.svelte';
	import StatCard from '#lib/features/admin/StatCard.svelte';
	import StatSkeleton from '#lib/features/admin/StatSkeleton.svelte';
	import TableSkeleton from '#lib/features/admin/TableSkeleton.svelte';
	import { fetchMetrics, type AdminMetrics } from '#lib/features/admin/admin-api.ts';
	import { dateTime, decimal } from '#lib/features/admin/format.ts';
	import type { PagedLoad } from '#lib/features/admin/paged.svelte.ts';
	import { messageOr, t } from '#lib/i18n/messages.ts';

	let metrics = $state<AdminMetrics>();
	let load = $state<PagedLoad>('loading');

	const METRICS_REFRESH_MS = 15_000;

	async function refresh(silent = false): Promise<void> {
		if (!silent) load = 'loading';
		try {
			metrics = await fetchMetrics();
			load = 'ready';
		} catch {
			if (!silent) load = 'error';
		}
	}

	onMount(() => {
		void refresh();
		const timer = setInterval(() => {
			if (document.visibilityState === 'visible') void refresh(true);
		}, METRICS_REFRESH_MS);
		return () => {
			clearInterval(timer);
		};
	});

	const metric = (value: number | null | undefined) =>
		value === undefined || value === null ? undefined : decimal(value);

	const SKELETON = { stats: 5, rows: 4, columns: 3 } as const;
	const statGrid =
		'grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-6 lg:*:col-span-2 lg:[&>*:nth-last-child(-n+2)]:col-span-3';

	const OUTBOX_COUNTS = /PENDING (\d+), FAILED (\d+)/;

	function jobStatus(name: string, status: string): string {
		const outbox = name === 'OUTBOX' ? OUTBOX_COUNTS.exec(status) : null;
		if (outbox) {
			const [, pending = '0', failed = '0'] = outbox;
			return t('admin.jobs.outbox', { pending, failed });
		}
		return messageOr(`admin.jobs.status.${status}`, status);
	}

	const lastRun = (lastRunAt: string | null | undefined, status: string) =>
		lastRunAt
			? dateTime(lastRunAt)
			: status === 'BELUM_ADA'
				? t('admin.jobs.never')
				: t('admin.jobs.notTracked');
</script>

<svelte:head>
	<title>{t('admin.home.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.home.title')} lead={t('admin.home.lead')} />

{#snippet placeholder()}
	<div class={statGrid}><StatSkeleton count={SKELETON.stats} /></div>
	<CardSkeleton><TableSkeleton rows={SKELETON.rows} columns={SKELETON.columns} /></CardSkeleton>
{/snippet}

<LoadBlock {load} empty={false} onretry={() => void refresh()} {placeholder}>
	{#if metrics}
		<div class={statGrid}>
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
		<AdminCard icon="clock" id="pekerjaan" title={t('admin.jobs.title')}>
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
									{jobStatus(job.name, job.status)}
								</td>
								<td class="py-2.5 tabular-nums">
									{lastRun(job.lastRunAt, job.status)}
								</td>
							</tr>
						{/each}
					</tbody>
				</table>
			</div>
		</AdminCard>
	{/if}
</LoadBlock>

<JobRunner onstarted={() => void refresh(true)} />
<ReplanForm />
