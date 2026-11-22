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
	<a
		href={resolve('/(public)')}
		class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand"
	>
		<Icon name="chevronLeft" size="md" />
		{t('nav.home')}
	</a>
</main>
