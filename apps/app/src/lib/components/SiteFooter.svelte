<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';

	const link = 'flex min-h-11 items-center text-on-brand hover:text-on-brand-muted';
</script>

<footer class="bg-ink text-sm leading-relaxed text-on-ink-muted">
	<div class="mx-auto flex max-w-6xl flex-col gap-5 px-5 pt-9 pb-10">
		<div class="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
			<span class="flex items-center gap-2 text-lg font-extrabold tracking-tight text-on-brand">
				<img src="/logo-mark.png" alt="" width="32" height="32" loading="lazy" />{t('app.name')}
			</span>
			<nav aria-label={t('nav.footer')} class="flex flex-wrap gap-x-6 text-[15px] font-semibold">
				<a class={link} href={resolve('/(public)/peta')}>{t('nav.map')}</a>
				<a class={link} href={resolve('/(public)/tentang-data')}>{t('nav.aboutData')}</a>
				<a class={link} href={resolve('/(public)/privasi')}>{t('nav.privacy')}</a>
			</nav>
		</div>
		<div class="flex flex-col gap-2 border-t border-on-ink-muted/20 pt-5">
			<p class="max-w-4xl">{t('footer.attribution')}</p>
			<p class="max-w-4xl">{t('footer.credit')}</p>
		</div>
	</div>
</footer>
