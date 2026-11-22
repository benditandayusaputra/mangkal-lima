<script lang="ts">
	import InfoSection from '#lib/features/landing/InfoSection.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	const STORED: readonly MessageKey[] = [
		'privacy.stored.profile',
		'privacy.stored.home',
		'privacy.stored.phone',
		'privacy.stored.age',
		'privacy.stored.reports',
		'privacy.stored.visits'
	];
	const PURPOSES: readonly MessageKey[] = [
		'privacy.why.plan',
		'privacy.why.score',
		'privacy.why.pilot'
	];
	const RETENTION: readonly MessageKey[] = [
		'privacy.retention.audio',
		'privacy.retention.voice',
		'privacy.retention.messages',
		'privacy.retention.reports',
		'privacy.retention.sim'
	];
	const REVOKE: readonly MessageKey[] = [
		'privacy.revoke.vendor',
		'privacy.revoke.companion',
		'privacy.revoke.effect'
	];
</script>

{#snippet bullets(items: readonly MessageKey[])}
	<ul class="flex list-disc flex-col gap-2 pl-6">
		{#each items as item (item)}
			<li>{t(item)}</li>
		{/each}
	</ul>
{/snippet}

<svelte:head>
	<title>{t('privacy.title')} | {t('app.name')}</title>
	<meta name="description" content={t('privacy.lead')} />
</svelte:head>

<article class="mx-auto flex max-w-3xl flex-col gap-12 px-5 pt-10 pb-20 lg:pt-16">
	<header class="flex flex-col gap-3">
		<h1 class="text-heading">{t('privacy.title')}</h1>
		<p class="text-lead text-ink-muted">{t('privacy.lead')}</p>
	</header>

	<InfoSection id="data-disimpan" icon="clipboard" title={t('privacy.stored.title')}>
		{@render bullets(STORED)}
	</InfoSection>

	<InfoSection id="tidak-disimpan" icon="ban" title={t('privacy.notStored.title')}>
		<p>{t('privacy.notStored.body')}</p>
	</InfoSection>

	<InfoSection id="untuk-apa" icon="list" title={t('privacy.why.title')}>
		{@render bullets(PURPOSES)}
		<p class="rounded-card bg-brand-soft p-4 font-bold text-brand">{t('privacy.why.never')}</p>
	</InfoSection>

	<InfoSection id="persetujuan" icon="check" title={t('privacy.consent.title')}>
		<p>{t('privacy.consent.body')}</p>
	</InfoSection>

	<InfoSection id="masa-simpan" icon="clock" title={t('privacy.retention.title')}>
		{@render bullets(RETENTION)}
	</InfoSection>

	<InfoSection id="cabut" icon="logout" title={t('privacy.revoke.title')}>
		{@render bullets(REVOKE)}
	</InfoSection>

	<InfoSection id="keamanan" icon="shield" title={t('privacy.security.title')}>
		<p>{t('privacy.security.body')}</p>
	</InfoSection>
</article>
