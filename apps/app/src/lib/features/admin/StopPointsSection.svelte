<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import AdminForm from './AdminForm.svelte';
	import ConfirmDelete from './ConfirmDelete.svelte';
	import EditorNotice from './EditorNotice.svelte';
	import LoadBlock from './LoadBlock.svelte';
	import Pager from './Pager.svelte';
	import StopPointFields from './StopPointFields.svelte';
	import { deleteStopPoint, listStopPoints, saveStopPoint } from './admin-api';
	import { emptyStopPoint, stopPointForm, toStopPointRequest } from './admin-forms';
	import { Editor } from './editor.svelte';
	import { PagedList } from './paged.svelte';

	const list = new PagedList(listStopPoints);
	const editor = new Editor(toStopPointRequest);

	onMount(() => {
		void list.refresh();
	});

	async function save(): Promise<void> {
		if (await editor.save(saveStopPoint)) await list.refresh(true);
	}

	async function remove(id: string): Promise<void> {
		if (await editor.remove(() => deleteStopPoint(id))) await list.refresh(true);
	}

	const small =
		'flex min-h-10 items-center gap-1.5 rounded-button border-[1.5px] border-line px-3 text-sm font-bold';
</script>

<AdminCard icon="pin" id="titik-singgah" title={t('admin.points.stops')}>
	{#snippet aside()}
		<button
			type="button"
			class="flex min-h-11 items-center gap-2 rounded-button bg-brand px-4 font-bold text-on-brand"
			onclick={() => {
				editor.open(emptyStopPoint());
			}}
		>
			<Icon name="plus" size="md" />
			{t('admin.points.addStop')}
		</button>
	{/snippet}
	{#if editor.form}
		<AdminForm
			dirty={editor.dirty}
			title={editor.editingId ? t('admin.action.edit') : t('admin.points.addStop')}
			error={editor.error}
			busy={editor.busy}
			onsubmit={() => void save()}
			oncancel={() => {
				editor.close();
			}}
		>
			<StopPointFields form={editor.form} />
		</AdminForm>
	{/if}
	<EditorNotice saved={editor.saved} removed={editor.removed} failure={editor.removeError} />
	<LoadBlock load={list.load} empty={list.items.length === 0} onretry={() => void list.refresh()}>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.points.label')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.points.kind')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.points.source')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.points.status')}</th>
						<th scope="col" class="py-2">{t('admin.action.actions')}</th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as point (point.id)}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">
								{point.label}
								{#if point.sheltered}
									<span class="block font-normal text-ink-muted">
										{t('admin.points.sheltered')}
									</span>
								{/if}
							</th>
							<td class="py-2.5 pr-3">{t(`kind.${point.kind}`)}</td>
							<td class="py-2.5 pr-3">{t(`source.${point.source}`)}</td>
							<td class="py-2.5 pr-3">
								{point.active ? t('admin.points.active') : t('admin.points.inactive')}
							</td>
							<td class="py-2.5">
								<span class="flex flex-wrap gap-1.5">
									<button
										type="button"
										class={small}
										aria-label="{t('admin.action.edit')} {point.label}"
										onclick={() => {
											editor.open(stopPointForm(point), point.id);
										}}
									>
										{t('admin.action.edit')}
									</button>
									<ConfirmDelete label={point.label} ondelete={() => remove(point.id)} />
								</span>
							</td>
						</tr>
					{/each}
				</tbody>
			</table>
		</div>
	</LoadBlock>
	<Pager {list} />
</AdminCard>
