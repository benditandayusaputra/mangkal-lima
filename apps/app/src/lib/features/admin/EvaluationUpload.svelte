<script lang="ts">
	import { asset } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import UploadDialog from './UploadDialog.svelte';
	import type { ImportResult } from './admin-api';

	let open = $state(false);
	let result = $state<ImportResult>();

	const button = 'flex min-h-12 items-center justify-center gap-2 rounded-button px-5 font-bold';
</script>

<AdminCard
	icon="upload"
	id="unggah-wawancara"
	title={t('admin.eval.upload')}
	lead={t('admin.eval.uploadLead')}
>
	<div class="flex flex-col gap-3 sm:flex-row">
		<button
			type="button"
			class="{button} bg-brand text-on-brand hover:bg-brand-strong"
			onclick={() => (open = true)}
		>
			<Icon name="upload" size="md" />{t('admin.eval.upload')}
		</button>
		<a
			href={asset('templat/wawancara.csv')}
			download="wawancara-template.csv"
			class="{button} border-[1.5px] border-line text-ink no-underline hover:border-brand hover:text-brand"
		>
			<Icon name="download" size="md" />{t('admin.eval.template')}
		</a>
	</div>
	{#if result}
		<div aria-live="polite" class="flex flex-col gap-3">
			<p class="flex items-center gap-2 font-bold text-success">
				<Icon name="check" size="md" />{t('admin.eval.imported', { count: result.imported })}
			</p>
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
		</div>
	{/if}
</AdminCard>

{#if open}
	<UploadDialog
		onclose={() => (open = false)}
		onimported={(imported: ImportResult) => {
			result = imported;
			open = false;
		}}
	/>
{/if}
