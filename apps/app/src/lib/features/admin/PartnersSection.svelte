<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { clockLabel } from '#lib/features/pedagang/format.ts';
	import { t } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import AdminForm from './AdminForm.svelte';
	import ConfirmDelete from './ConfirmDelete.svelte';
	import EditorNotice from './EditorNotice.svelte';
	import LoadBlock from './LoadBlock.svelte';
	import Pager from './Pager.svelte';
	import PartnerFields from './PartnerFields.svelte';
	import { deletePartner, listPartners, savePartner } from './admin-api';
	import { emptyPartner, partnerForm, toPartnerRequest } from './admin-forms';
	import { Editor } from './editor.svelte';
	import { PagedList } from './paged.svelte';

	const list = new PagedList(listPartners);
	const editor = new Editor(toPartnerRequest);

	onMount(() => {
		void list.refresh();
	});

	async function save(): Promise<void> {
		if (await editor.save(savePartner)) await list.refresh(true);
	}

	async function remove(id: string): Promise<void> {
		if (await editor.remove(() => deletePartner(id))) await list.refresh(true);
	}

	const hours = (from?: string, to?: string) =>
		from && to ? t('companion.plan.range', { start: clockLabel(from), end: clockLabel(to) }) : '';
	const small =
		'flex min-h-10 items-center gap-1.5 rounded-button border-[1.5px] border-line px-3 text-sm font-bold';
</script>

<AdminCard icon="store" id="titik-mitra" title={t('admin.points.partners')}>
	{#snippet aside()}
		<button
			type="button"
			class="flex min-h-11 items-center gap-2 rounded-button bg-brand px-4 font-bold text-on-brand"
			onclick={() => {
				editor.open(emptyPartner());
			}}
		>
			<Icon name="plus" size="md" />
			{t('admin.points.addPartner')}
		</button>
	{/snippet}
	{#if editor.form}
		<AdminForm
			dirty={editor.dirty}
			title={editor.editingId ? t('admin.action.edit') : t('admin.points.addPartner')}
			error={editor.error}
			busy={editor.busy}
			onsubmit={() => void save()}
			oncancel={() => {
				editor.close();
			}}
		>
			<PartnerFields form={editor.form} />
		</AdminForm>
	{/if}
	<EditorNotice saved={editor.saved} removed={editor.removed} failure={editor.removeError} />
	<LoadBlock load={list.load} empty={list.items.length === 0} onretry={() => void list.refresh()}>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.points.label')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.partners.owner')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.partners.hours')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.points.status')}</th>
						<th scope="col" class="py-2">{t('admin.action.actions')}</th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as partner (partner.stopPointId)}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">{partner.label}</th>
							<td class="py-2.5 pr-3">
								{partner.ownerName}
								{#if partner.contact}
									<span class="block text-ink-muted">{partner.contact}</span>
								{/if}
							</td>
							<td class="py-2.5 pr-3 tabular-nums">{hours(partner.openFrom, partner.openTo)}</td>
							<td class="py-2.5 pr-3">
								{partner.active ? t('admin.points.active') : t('admin.points.inactive')}
							</td>
							<td class="py-2.5">
								<span class="flex flex-wrap gap-1.5">
									<button
										type="button"
										class={small}
										aria-label="{t('admin.action.edit')} {partner.label}"
										onclick={() => {
											editor.open(partnerForm(partner), partner.stopPointId);
										}}
									>
										{t('admin.action.edit')}
									</button>
									<ConfirmDelete
										label={partner.label}
										ondelete={() => remove(partner.stopPointId)}
									/>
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
