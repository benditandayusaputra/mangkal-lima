<script lang="ts">
	import { resolve } from '$app/paths';
	import { page } from '$app/state';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	interface Props {
		readonly superadmin: boolean;
	}

	const { superadmin }: Props = $props();

	interface Item {
		readonly href: string;
		readonly icon: IconName;
		readonly label: MessageKey;
		readonly superadminOnly?: boolean;
	}

	const ITEMS: readonly Item[] = [
		{ href: resolve('/(admin)/admin'), icon: 'home', label: 'admin.nav.home' },
		{ href: resolve('/(admin)/admin/titik'), icon: 'pin', label: 'admin.nav.points' },
		{ href: resolve('/(admin)/admin/acara'), icon: 'calendar', label: 'admin.nav.events' },
		{ href: resolve('/(admin)/admin/laporan'), icon: 'shield', label: 'admin.nav.reports' },
		{ href: resolve('/(admin)/admin/evaluasi'), icon: 'clipboard', label: 'admin.nav.evaluation' },
		{ href: resolve('/(admin)/admin/analisis'), icon: 'sliders', label: 'admin.nav.analysis' },
		{
			href: resolve('/(admin)/admin/akun'),
			icon: 'users',
			label: 'admin.nav.users',
			superadminOnly: true
		}
	];
</script>

<nav aria-label={t('admin.nav.label')} class="-mx-5 overflow-x-auto px-5 lg:mx-0 lg:px-0">
	<ul class="flex gap-1 lg:flex-col">
		{#each ITEMS as item (item.href)}
			{#if superadmin || item.superadminOnly !== true}
				{@const current = page.url.pathname === item.href}
				<li>
					<a
						href={item.href}
						aria-current={current ? 'page' : undefined}
						class="flex min-h-11 items-center gap-2.5 rounded-xl px-3 font-bold whitespace-nowrap no-underline {current
							? 'bg-brand-soft text-brand'
							: 'text-ink hover:bg-surface hover:text-brand'}"
					>
						<Icon name={item.icon} size="md" />
						{t(item.label)}
					</a>
				</li>
			{/if}
		{/each}
	</ul>
</nav>
