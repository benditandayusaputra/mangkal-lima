<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const NOT_FOUND = 404;
	const title = $derived(
		page.status === NOT_FOUND ? t('errors.pageNotFound') : t('errors.generic')
	);
</script>

<svelte:head>
	<title>{title} | {t('app.name')}</title>
</svelte:head>

<SiteHeader />
<main id="main" tabindex="-1" class="mx-auto flex max-w-3xl flex-col gap-4 px-5 pt-12 pb-20">
	<h1 class="text-heading">{title}</h1>
	<p class="text-lead text-ink-muted">
		{page.status === NOT_FOUND ? t('errors.pageNotFoundBody') : t('errors.genericBody')}
	</p>
	<div class="flex flex-col gap-3 sm:flex-row">
		<a
			href={resolve('/(public)')}
			class="flex min-h-12 items-center justify-center gap-2 rounded-button bg-brand px-5 font-bold text-on-brand no-underline"
		>
			<Icon name="home" size="md" />
			{t('nav.home')}
		</a>
		<a
			href={resolve('/(public)/peta')}
			class="flex min-h-12 items-center justify-center gap-2 rounded-button border-[1.5px] border-line px-5 font-bold text-ink no-underline"
		>
			<Icon name="map" size="md" />
			{t('errors.openMap')}
		</a>
	</div>
</main>
