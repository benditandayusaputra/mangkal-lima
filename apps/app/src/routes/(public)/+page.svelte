<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('app.name')}</title>
	<meta name="description" content={t('app.description')} />
</svelte:head>

<h1 class="text-3xl font-extrabold tracking-tight">{t('landing.title')}</h1>
<p class="mt-3 text-lg text-ink-muted">{t('landing.lead')}</p>
