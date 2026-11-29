<script lang="ts">
	import ChoiceChips from '#lib/components/form/ChoiceChips.svelte';
	import TextField from '#lib/components/form/TextField.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import { replan, type ReplanScope } from './admin-api';

	const SCOPES: readonly ReplanScope[] = ['ALL', 'AREA', 'VENDOR'];
	const AREA_MAX = 80;

	let scope = $state<ReplanScope | undefined>('ALL');
	let target = $state('');
	let status = $state<'idle' | 'busy' | 'failed'>('idle');
	let queued = $state<number>();

	async function submit(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (scope === undefined) return;
		status = 'busy';
		queued = undefined;
		try {
			const value = target.trim();
			queued = await replan({
				scope,
				area: scope === 'AREA' ? value : undefined,
				vendorId: scope === 'VENDOR' ? value : undefined
			});
			status = 'idle';
		} catch {
			status = 'failed';
		}
	}
</script>

<AdminCard
	icon="refresh"
	id="buat-ulang"
	title={t('admin.replan.title')}
	lead={t('admin.replan.lead')}
>
	<form class="flex flex-col gap-4" onsubmit={submit}>
		<ChoiceChips
			name="cakupan"
			legend={t('admin.replan.scope')}
			choices={SCOPES.map((value) => ({ value, label: t(`admin.replan.${value}`) }))}
			bind:value={scope}
		/>
		{#if scope === 'AREA' || scope === 'VENDOR'}
			<TextField
				id="target-replan"
				label={scope === 'AREA' ? t('admin.replan.area') : t('admin.replan.vendor')}
				maxlength={AREA_MAX}
				required
				bind:value={target}
			/>
		{/if}
		<button
			type="submit"
			disabled={status === 'busy'}
			class="flex min-h-12 items-center justify-center self-start rounded-button bg-brand px-5 font-bold text-on-brand"
		>
			{t('admin.replan.submit')}
		</button>
		<div aria-live="polite">
			{#if queued !== undefined}
				<p class="font-bold text-success">{t('admin.replan.done', { count: queued })}</p>
			{:else if status === 'failed'}
				<p class="font-bold text-danger">{t('errors.generic')}</p>
			{/if}
		</div>
	</form>
</AdminCard>
