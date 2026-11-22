<script lang="ts">
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import PartnersSection from '#lib/features/admin/PartnersSection.svelte';
	import StopPointsSection from '#lib/features/admin/StopPointsSection.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('admin.points.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.points.title')} lead={t('admin.points.lead')} />
<StopPointsSection />
<PartnersSection />
