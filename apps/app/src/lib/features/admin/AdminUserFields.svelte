<script lang="ts">
	import TextField from '#lib/components/form/TextField.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import {
		ADMIN_USER_ROLES,
		EMAIL_MAX,
		NAME_MAX,
		PASSWORD_MAX,
		PASSWORD_MIN,
		type AdminUserForm
	} from './admin-users';

	interface Props {
		form: AdminUserForm;
	}

	const { form }: Props = $props();
	const field = 'min-h-12 w-full rounded-xl border-[1.5px] border-line bg-surface px-3 text-ink';
</script>

<TextField
	id="akun-nama"
	label={t('admin.users.name')}
	autocomplete="off"
	maxlength={NAME_MAX}
	required
	bind:value={form.displayName}
/>
<TextField
	id="akun-email"
	label={t('admin.users.email')}
	type="email"
	autocomplete="off"
	maxlength={EMAIL_MAX}
	required
	bind:value={form.email}
/>
<TextField
	id="akun-sandi"
	label={t('admin.users.password')}
	hint={t('admin.users.passwordHint')}
	type="password"
	autocomplete="new-password"
	minlength={PASSWORD_MIN}
	maxlength={PASSWORD_MAX}
	required
	bind:value={form.password}
/>
<label class="flex flex-col gap-1.5 font-bold">
	{t('admin.users.role')}
	<select bind:value={form.role} class={field}>
		{#each ADMIN_USER_ROLES as role (role)}
			<option value={role}>{t(`admin.users.role.${role}`)}</option>
		{/each}
	</select>
</label>
