<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
	import ThemeToggle from './ThemeToggle.svelte';
</script>

<header class="sticky top-0 z-40 border-b border-line-soft bg-surface/90 backdrop-blur-md">
	<div class="mx-auto flex min-h-17 max-w-6xl items-center justify-between gap-4 px-5">
		<a
			href={resolve('/(public)')}
			aria-label={t('nav.home')}
			class="flex items-center gap-2 text-ink no-underline hover:text-ink"
		>
			<img src="/logo.png" alt="" width="123" height="40" class="dark:hidden" />
			<img src="/logo-dark.png" alt="" width="123" height="40" class="hidden dark:block" />
		</a>
		<div class="flex items-center gap-1">
			<nav aria-label={t('nav.main')}>
				<a
					href={resolve('/(public)/peta')}
					class="flex min-h-11 items-center px-3 font-bold text-ink no-underline hover:text-brand"
				>
					{t('nav.map')}
				</a>
			</nav>
			<ThemeToggle />
		</div>
	</div>
</header>
