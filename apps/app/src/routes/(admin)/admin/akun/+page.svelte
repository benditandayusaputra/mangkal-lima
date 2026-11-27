<script lang="ts">
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import AdminUsersSection from '#lib/features/admin/AdminUsersSection.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('admin.users.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.users.title')} lead={t('admin.users.lead')} />
<AdminUsersSection />
