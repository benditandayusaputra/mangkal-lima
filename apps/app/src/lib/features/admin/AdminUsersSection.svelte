<script lang="ts">
	import { onMount } from 'svelte';
	import { ApiError, messageKeyForCode } from '#lib/api/errors.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import AdminCard from './AdminCard.svelte';
	import AdminForm from './AdminForm.svelte';
	import AdminUserFields from './AdminUserFields.svelte';
	import ConfirmDelete from './ConfirmDelete.svelte';
	import LoadBlock from './LoadBlock.svelte';
	import Pager from './Pager.svelte';
	import {
		createAdminUser,
		deleteAdminUser,
		listAdminUsers,
		resetAdminPasskeys,
		updateAdminUser,
		type AdminUser
	} from './admin-api';
	import { emptyAdminUser, toAdminUserRequest } from './admin-users';
	import { Editor } from './editor.svelte';
	import { PagedList } from './paged.svelte';

	const list = new PagedList(listAdminUsers);
	const editor = new Editor(toAdminUserRequest);
	let notice = $state<MessageKey>();
	let failure = $state<MessageKey>();

	onMount(() => {
		void list.refresh();
	});

	async function save(): Promise<void> {
		if (await editor.save(createAdminUser)) await list.refresh(true);
	}

	async function act(action: () => Promise<unknown>, done: MessageKey): Promise<void> {
		notice = undefined;
		failure = undefined;
		editor.saved = false;
		try {
			await action();
			notice = done;
		} catch (error) {
			failure = error instanceof ApiError ? messageKeyForCode(error.code) : 'errors.generic';
		}
		await list.refresh();
	}

	const toggleLabel = (user: AdminUser) =>
		user.disabled ? t('admin.users.enable') : t('admin.users.disable');

	const toggle = (user: AdminUser) =>
		act(
			() => updateAdminUser(user.id, { disabled: !user.disabled }),
			user.disabled ? 'admin.users.enabled' : 'admin.users.disabledDone'
		);

	const small =
		'flex min-h-10 items-center gap-1.5 rounded-button border-[1.5px] border-line px-3 text-sm font-bold';
</script>

<AdminCard icon="users" id="akun-admin" title={t('admin.users.list')}>
	{#snippet aside()}
		<button
			type="button"
			class="flex min-h-11 items-center gap-2 rounded-button bg-brand px-4 font-bold text-on-brand"
			onclick={() => {
				editor.open(emptyAdminUser());
			}}
		>
			<Icon name="plus" size="md" />
			{t('admin.users.add')}
		</button>
	{/snippet}
	{#if editor.form}
		<AdminForm
			dirty={editor.dirty}
			title={t('admin.users.add')}
			error={editor.error}
			busy={editor.busy}
			onsubmit={() => void save()}
			oncancel={() => {
				editor.close();
			}}
		>
			<AdminUserFields form={editor.form} />
		</AdminForm>
	{/if}
	<div aria-live="polite">
		{#if editor.saved}
			<p class="font-bold text-success">{t('admin.users.created')}</p>
		{:else if notice}
			<p class="font-bold text-success">{t(notice)}</p>
		{/if}
	</div>
	{#if failure}
		<p role="alert" class="font-bold text-danger">{t(failure)}</p>
	{/if}
	<LoadBlock load={list.load} empty={list.items.length === 0} onretry={() => void list.refresh()}>
		<div class="overflow-x-auto">
			<table class="w-full text-left text-sm">
				<thead class="text-ink-muted">
					<tr>
						<th scope="col" class="py-2 pr-3">{t('admin.users.name')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.users.role')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.users.passkey')}</th>
						<th scope="col" class="py-2 pr-3">{t('admin.points.status')}</th>
						<th scope="col" class="py-2">{t('admin.action.actions')}</th>
					</tr>
				</thead>
				<tbody>
					{#each list.items as user (user.id)}
						<tr class="border-t border-line-soft">
							<th scope="row" class="py-2.5 pr-3 font-bold">
								{user.displayName}
								<span class="block font-normal break-all text-ink-muted">{user.email}</span>
							</th>
							<td class="py-2.5 pr-3">{t(`admin.users.role.${user.role}`)}</td>
							<td class="py-2.5 pr-3">
								{user.hasPasskey ? t('admin.users.passkeyYes') : t('admin.users.passkeyNo')}
							</td>
							<td class="py-2.5 pr-3">
								{user.disabled ? t('admin.points.inactive') : t('admin.points.active')}
							</td>
							<td class="py-2.5">
								<span class="flex flex-wrap gap-1.5">
									<button
										type="button"
										class={small}
										aria-label="{toggleLabel(user)} {user.displayName}"
										onclick={() => void toggle(user)}
									>
										{toggleLabel(user)}
									</button>
									{#if user.hasPasskey}
										<button
											type="button"
											class={small}
											aria-label="{t('admin.users.resetPasskey')} {user.displayName}"
											onclick={() =>
												void act(() => resetAdminPasskeys(user.id), 'admin.users.passkeyReset')}
										>
											{t('admin.users.resetPasskey')}
										</button>
									{/if}
									<ConfirmDelete
										label={user.displayName}
										ondelete={() => act(() => deleteAdminUser(user.id), 'admin.users.deleted')}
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
