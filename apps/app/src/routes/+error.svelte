<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const NOT_FOUND = 404;
</script>

<SiteHeader />
<main id="main" tabindex="-1" class="mx-auto max-w-3xl p-6">
	<h1 class="text-2xl font-extrabold">
		{page.status === NOT_FOUND ? t('errors.pageNotFound') : t('errors.generic')}
	</h1>
	<a href={resolve('/(public)')} class="mt-4 inline-block font-semibold">{t('app.name')}</a>
</main>
