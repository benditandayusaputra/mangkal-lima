<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';

	const heading = 'text-sm font-bold text-white';
	const link = 'flex min-h-11 items-center text-[15px] text-on-ink-muted hover:text-white';
</script>

<footer class="bg-footer text-on-ink-muted">
	<div class="mx-auto flex max-w-6xl flex-col gap-10 px-5 pt-14 pb-10">
		<div class="grid gap-10 sm:grid-cols-2 lg:grid-cols-[2fr_1fr_1fr]">
			<div class="flex max-w-sm flex-col gap-4 sm:col-span-2 lg:col-span-1">
				<a href={resolve('/(public)')} aria-label={t('nav.home')} class="self-start">
					<img src="/logo-dark.webp" alt="" width="123" height="40" loading="lazy" />
				</a>
				<p class="text-[15px] leading-relaxed">{t('app.description')}</p>
			</div>
			<nav aria-labelledby="footer-explore" class="flex flex-col gap-1">
				<h2 id="footer-explore" class={heading}>{t('footer.explore')}</h2>
				<a class={link} href={resolve('/(public)/peta')}>{t('map.title')}</a>
				<a class={link} href={resolve('/(public)/coba')}>{t('landing.ctaTry')}</a>
			</nav>
			<nav aria-labelledby="footer-info" class="flex flex-col gap-1">
				<h2 id="footer-info" class={heading}>{t('footer.info')}</h2>
				<a class={link} href={resolve('/(public)/tentang-data')}>{t('nav.aboutData')}</a>
				<a class={link} href={resolve('/(public)/privasi')}>{t('nav.privacy')}</a>
			</nav>
		</div>
		<div class="flex flex-col gap-2 border-t border-white/10 pt-6 text-sm leading-relaxed">
			<p class="max-w-4xl">{t('footer.attribution')}</p>
			<div class="flex flex-col gap-1 sm:flex-row sm:justify-between sm:gap-6">
				<p>{t('footer.credit')}</p>
				<p class="flex-none">{t('footer.copyright')}</p>
			</div>
		</div>
	</div>
</footer>
