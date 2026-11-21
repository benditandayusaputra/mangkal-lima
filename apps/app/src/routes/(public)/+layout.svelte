<script lang="ts">
	import { resolve } from '$app/paths';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
</script>

<SiteHeader />
<main id="main" tabindex="-1" class="mx-auto max-w-3xl p-6">
	{@render children()}
</main>
<footer class="border-t border-line-soft">
	<nav aria-label={t('nav.footer')} class="mx-auto flex max-w-3xl gap-6 p-6">
		<a href={resolve('/(public)/tentang-data')}>{t('nav.aboutData')}</a>
		<a href={resolve('/(public)/privasi')}>{t('nav.privacy')}</a>
	</nav>
</footer>
