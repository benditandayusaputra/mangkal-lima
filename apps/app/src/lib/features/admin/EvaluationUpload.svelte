<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import { importInterviews, type ImportResult } from './admin-api';

	const MAX_BYTES = 2_097_152;

	let files = $state<FileList>();
	let busy = $state(false);
	let result = $state<ImportResult>();
	let error = $state<MessageKey>();

	async function upload(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		const file = files?.[0];
		if (file === undefined) return;
		error = undefined;
		result = undefined;
		if (file.size > MAX_BYTES) {
			error = 'admin.eval.tooLarge';
			return;
		}
		busy = true;
		try {
			result = await importInterviews(file);
		} catch {
			error = 'errors.generic';
		} finally {
			busy = false;
		}
	}
</script>

<AdminCard id="unggah-wawancara" title={t('admin.eval.upload')}>
	<form class="flex flex-col gap-3" onsubmit={upload}>
		<label class="flex flex-col gap-1.5 font-bold">
			{t('admin.eval.file')}
			<input
				type="file"
				accept=".csv,text/csv"
				required
				bind:files
				class="rounded-xl border-[1.5px] border-line bg-surface p-2.5 font-normal file:mr-3 file:min-h-10 file:cursor-pointer file:rounded-button file:border-0 file:bg-brand-soft file:px-4 file:font-bold file:text-brand"
			/>
		</label>
		<button
			type="submit"
			disabled={busy}
			class="flex min-h-12 items-center gap-2 self-start rounded-button bg-brand px-5 font-bold text-on-brand"
		>
			<Icon name="clipboard" size="md" />
			{busy ? t('admin.eval.uploading') : t('admin.eval.upload')}
		</button>
	</form>
	<div aria-live="polite" class="flex flex-col gap-3">
		{#if error}
			<p class="font-bold text-danger">{t(error)}</p>
		{:else if result}
			<p class="font-bold text-success">{t('admin.eval.imported', { count: result.imported })}</p>
			{#if result.problems.length > 0}
				<table class="w-full text-left text-sm">
					<caption class="mb-2 text-left font-bold">{t('admin.eval.problems')}</caption>
					<thead class="text-ink-muted">
						<tr>
							<th scope="col" class="py-1.5 pr-3">{t('admin.eval.row')}</th>
							<th scope="col" class="py-1.5">{t('admin.eval.message')}</th>
						</tr>
					</thead>
					<tbody>
						{#each result.problems as problem (problem.index)}
							<tr class="border-t border-line-soft">
								<td class="py-1.5 pr-3 tabular-nums">{problem.index}</td>
								<td class="py-1.5">{problem.message}</td>
							</tr>
						{/each}
					</tbody>
				</table>
			{/if}
		{/if}
	</div>
</AdminCard>
