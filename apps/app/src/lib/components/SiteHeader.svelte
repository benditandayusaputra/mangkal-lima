<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
</script>

<header class="border-b border-line-soft bg-surface">
	<div class="mx-auto flex min-h-17 max-w-6xl items-center justify-between gap-4 px-5">
		<a
			href={resolve('/(public)')}
			aria-label={t('nav.home')}
			class="flex items-center gap-2 text-ink no-underline hover:text-ink"
		>
			<img src="/favicon.svg" alt="" width="36" height="36" />
			<span class="text-xl font-extrabold tracking-tight lowercase">{t('app.name')}</span>
		</a>
		<nav aria-label={t('nav.main')}>
			<a
				href={resolve('/(public)/peta')}
				class="flex min-h-11 items-center px-3 font-bold text-ink no-underline hover:text-brand"
			>
				{t('nav.map')}
			</a>
		</nav>
	</div>
</header>
