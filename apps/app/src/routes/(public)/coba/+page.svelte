<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('coba.title')} | {t('app.name')}</title>
</svelte:head>

<div class="mx-auto flex max-w-3xl flex-col gap-4 p-6">
	<h1 class="text-3xl font-extrabold tracking-tight">{t('coba.title')}</h1>
	<p class="text-lg text-ink-muted">{t('coba.soon')}</p>
	<a href={resolve('/(public)/peta')} class="self-start font-bold">{t('landing.ctaMap')}</a>
</div>
