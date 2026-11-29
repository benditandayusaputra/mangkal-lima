<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { REASON_LOOK, TONE_BADGE } from '#lib/features/pedagang/tones.ts';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import type { AnalysisActionType, MissedStop } from './admin-api';

	interface Props {
		readonly stops: readonly MissedStop[];
		readonly acted: Readonly<Record<string, AnalysisActionType>>;
		readonly onact: (stop: MissedStop, action: AnalysisActionType) => Promise<void>;
	}

	const { stops, acted, onact }: Props = $props();
	const ACTIONS: readonly AnalysisActionType[] = [
		'TURUNKAN_PRIORITAS',
		'TANDAI_SAINGAN',
		'ABAIKAN'
	];

	let busy = $state<string>();
	let failed = $state<string>();

	async function act(stop: MissedStop, action: AnalysisActionType): Promise<void> {
		busy = stop.stopPointId;
		failed = undefined;
		try {
			await onact(stop, action);
		} catch {
			failed = stop.stopPointId;
		} finally {
			busy = undefined;
		}
	}
</script>

<AdminCard
	icon="alert"
	id="titik-meleset"
	title={t('admin.analysis.missed')}
	lead={t('admin.analysis.missedLead')}
>
	{#snippet aside()}
		<span class="rounded-pill bg-danger-soft px-3 py-1 text-sm font-bold text-danger">
			{t('admin.analysis.missedCount', { count: stops.length })}
		</span>
	{/snippet}
	{#if stops.length === 0}
		<p class="text-ink-muted">{t('admin.analysis.missedEmpty')}</p>
	{:else}
		<ul class="flex flex-col gap-3">
			{#each stops as stop (stop.stopPointId)}
				{@const reason = stop.topReason ? REASON_LOOK[stop.topReason] : undefined}
				<li class="flex flex-col gap-3 rounded-xl border-[1.5px] border-line-soft p-4">
					<div class="flex flex-wrap items-start justify-between gap-2">
						<div class="flex flex-col gap-0.5">
							<h3 class="font-bold">{stop.label}</h3>
							<p class="text-sm text-ink-muted">
								{t('admin.analysis.missedMeta', {
									score: stop.score,
									sepi: Math.round(stop.sepiShare * stop.countedReports),
									reports: stop.countedReports
								})}
							</p>
						</div>
						{#if reason}
							<span
								class="flex items-center gap-1.5 rounded-pill px-2.5 py-1 text-sm font-bold {TONE_BADGE[
									reason.tone
								]}"
							>
								<Icon name={reason.icon} size="sm" />
								{t(reason.label)}
							</span>
						{/if}
					</div>
					{#if acted[stop.stopPointId]}
						<p role="status" class="font-bold text-success">{t('admin.analysis.actionDone')}</p>
					{:else}
						<div class="flex flex-wrap gap-2">
							{#each ACTIONS as action (action)}
								<button
									type="button"
									disabled={busy === stop.stopPointId}
									class="flex min-h-10 items-center rounded-button border-[1.5px] border-line px-3 text-sm font-bold"
									onclick={() => void act(stop, action)}
								>
									{t(`admin.analysis.action.${action}`)}
								</button>
							{/each}
						</div>
					{/if}
					{#if failed === stop.stopPointId}
						<p role="alert" class="font-bold text-danger">{t('errors.generic')}</p>
					{/if}
				</li>
			{/each}
		</ul>
	{/if}
</AdminCard>
