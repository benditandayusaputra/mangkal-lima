<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';

	const link = 'flex min-h-8 items-center text-on-brand hover:text-on-brand-muted';
</script>

<footer class="bg-ink text-sm leading-relaxed text-on-ink-muted">
	<div class="mx-auto flex max-w-6xl flex-col gap-3 px-5 pt-7 pb-9">
		<div class="flex flex-wrap items-center justify-between gap-3">
			<span class="flex items-center gap-2 text-lg font-extrabold tracking-tight text-on-brand">
				<img src="/logo-mark.png" alt="" width="32" height="32" loading="lazy" />{t('app.name')}
			</span>
			<nav aria-label={t('nav.footer')} class="flex flex-wrap gap-x-5 gap-y-1">
				<a class={link} href={resolve('/(public)/peta')}>{t('nav.map')}</a>
				<a class={link} href={resolve('/(public)/tentang-data')}>{t('nav.aboutData')}</a>
				<a class={link} href={resolve('/(public)/privasi')}>{t('nav.privacy')}</a>
			</nav>
		</div>
		<p>{t('footer.attribution')}</p>
		<p>{t('footer.credit')}</p>
	</div>
</footer>
