<script lang="ts">
	import { ApiError, messageKeyForCode } from '#lib/api/errors.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import { runJob, type AdminJob } from './admin-api';

	interface Props {
		readonly onstarted: () => void;
	}

	const { onstarted }: Props = $props();
	const JOBS: readonly AdminJob[] = ['BASE_SCORES', 'DAILY_PLANS', 'WEATHER', 'QUALITY'];

	let running = $state<AdminJob>();
	let started = $state<AdminJob>();
	let failure = $state<MessageKey>();

	async function start(job: AdminJob): Promise<void> {
		running = job;
		started = undefined;
		failure = undefined;
		try {
			await runJob(job);
			started = job;
			onstarted();
		} catch (error) {
			failure = error instanceof ApiError ? messageKeyForCode(error.code) : 'errors.generic';
		} finally {
			running = undefined;
		}
	}
</script>

<AdminCard
	icon="play"
	id="jalankan-pekerjaan"
	title={t('admin.jobs.runTitle')}
	lead={t('admin.jobs.runLead')}
>
	<ul class="grid gap-3 md:grid-cols-2">
		{#each JOBS as job (job)}
			<li class="flex flex-col gap-2 rounded-card border-[1.5px] border-line-soft p-4">
				<span class="font-bold">{t(`admin.jobs.run.${job}`)}</span>
				<span class="text-sm text-ink-muted">{t(`admin.jobs.runHint.${job}`)}</span>
				<button
					type="button"
					disabled={running !== undefined}
					aria-label="{t('admin.jobs.start')} {t(`admin.jobs.run.${job}`)}"
					class="mt-auto flex min-h-11 items-center justify-center rounded-button border-[1.5px] border-brand px-4 font-bold text-brand"
					onclick={() => void start(job)}
				>
					{running === job ? t('admin.jobs.starting') : t('admin.jobs.start')}
				</button>
			</li>
		{/each}
	</ul>
	<div aria-live="polite">
		{#if started}
			<p class="font-bold text-success">
				{t('admin.jobs.started', { job: t(`admin.jobs.run.${started}`) })}
			</p>
		{/if}
	</div>
	{#if failure}
		<p role="alert" class="font-bold text-danger">{t(failure)}</p>
	{/if}
</AdminCard>
