<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const items = [
		{ href: resolve('/(vendor)/p'), icon: 'home', label: 'vendor.nav.today' },
		{ href: resolve('/(vendor)/p/jadwal'), icon: 'list', label: 'vendor.nav.plan' },
		{ href: resolve('/(vendor)/p/riwayat'), icon: 'history', label: 'vendor.nav.history' },
		{ href: resolve('/(vendor)/p/atur'), icon: 'sliders', label: 'vendor.nav.settings' }
	] as const;
	const REPORT_PREFIX = `${items[0].href}/lapor/`;
</script>

<nav
	aria-label={t('vendor.nav.label')}
	class="fixed inset-x-0 bottom-0 z-10 border-t border-line-soft bg-surface pb-[env(safe-area-inset-bottom)]"
>
	<ul class="mx-auto grid max-w-md grid-cols-4 md:max-w-3xl">
		{#each items as item (item.href)}
			{@const current =
				page.url.pathname === item.href ||
				(item.href === items[0].href && page.url.pathname.startsWith(REPORT_PREFIX))}
			<li>
				<a
					href={item.href}
					aria-current={current ? 'page' : undefined}
					class="flex min-h-17 flex-col items-center justify-center gap-0.5 text-[17px] font-bold no-underline {current
						? 'text-brand'
						: 'text-ink-subtle'}"
				>
					<span
						class="flex h-8 w-14 items-center justify-center rounded-pill {current
							? 'bg-brand-soft'
							: ''}"
					>
						<Icon name={item.icon} />
					</span>
					{t(item.label)}
				</a>
			</li>
		{/each}
	</ul>
</nav>
