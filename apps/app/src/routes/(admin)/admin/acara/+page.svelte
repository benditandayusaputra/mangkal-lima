<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import AdminCard from '#lib/features/admin/AdminCard.svelte';
	import AdminForm from '#lib/features/admin/AdminForm.svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import ConfirmDelete from '#lib/features/admin/ConfirmDelete.svelte';
	import EditorNotice from '#lib/features/admin/EditorNotice.svelte';
	import EventFields from '#lib/features/admin/EventFields.svelte';
	import LoadBlock from '#lib/features/admin/LoadBlock.svelte';
	import Pager from '#lib/features/admin/Pager.svelte';
	import { deleteEvent, listEvents, saveEvent } from '#lib/features/admin/admin-api.ts';
	import { emptyEvent, eventForm, toEventRequest } from '#lib/features/admin/admin-forms.ts';
	import { Editor } from '#lib/features/admin/editor.svelte.ts';
	import { dateTime, decimal } from '#lib/features/admin/format.ts';
	import { PagedList } from '#lib/features/admin/paged.svelte.ts';
	import { t } from '#lib/i18n/messages.ts';

	const list = new PagedList(listEvents);
	const editor = new Editor(toEventRequest);

	onMount(() => {
		void list.refresh();
	});

	async function save(): Promise<void> {
		if (await editor.save(saveEvent)) await list.refresh(true);
	}

	async function remove(id: string): Promise<void> {
		if (await editor.remove(() => deleteEvent(id))) await list.refresh(true);
	}

	const small =
		'flex min-h-10 items-center gap-1.5 rounded-button border-[1.5px] border-line px-3 text-sm font-bold';
</script>

<svelte:head>
	<title>{t('admin.events.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.events.title')} lead={t('admin.events.lead')}>
	{#snippet action()}
		<button
			type="button"
			class="flex min-h-12 items-center gap-2 self-start rounded-button bg-brand px-5 font-bold text-on-brand sm:self-auto"
			onclick={() => {
				editor.open(emptyEvent(Date.now()));
			}}
		>
			<Icon name="plus" size="md" />
			{t('admin.events.add')}
		</button>
	{/snippet}
</AdminHeading>

{#if editor.form}
	<AdminForm
		dirty={editor.dirty}
		title={editor.editingId ? t('admin.action.edit') : t('admin.events.add')}
		error={editor.error}
		busy={editor.busy}
		onsubmit={() => void save()}
		oncancel={() => {
			editor.close();
		}}
	>
		<EventFields form={editor.form} />
	</AdminForm>
{/if}
<EditorNotice
	saved={editor.saved}
	removed={editor.removed}
	failure={editor.removeError}
	savedLabel="admin.events.saved"
/>

<AdminCard icon="calendar" id="daftar-acara" title={t('admin.events.title')}>
	<LoadBlock load={list.load} empty={list.items.length === 0} onretry={() => void list.refresh()}>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.events.name')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.events.when')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.events.radius')}</th>
						<th scope="col" class="py-2">{t('admin.action.actions')}</th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as event (event.id)}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">{event.name}</th>
							<td class="py-2.5 pr-3 tabular-nums">
								{t('admin.analysis.range', {
									from: dateTime(event.startsAt),
									to: dateTime(event.endsAt)
								})}
							</td>
							<td class="py-2.5 pr-3 tabular-nums">
								{t('admin.events.radiusValue', {
									radius: event.radiusM,
									multiplier: decimal(event.demandMultiplier)
								})}
							</td>
							<td class="py-2.5">
								<span class="flex flex-wrap gap-1.5">
									<button
										type="button"
										class={small}
										aria-label="{t('admin.action.edit')} {event.name}"
										onclick={() => {
											editor.open(eventForm(event), event.id);
										}}
									>
										{t('admin.action.edit')}
									</button>
									<ConfirmDelete label={event.name} ondelete={() => remove(event.id)} />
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
