<script lang="ts" generics="Item">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { PagedList } from './paged.svelte';

	interface Props {
		readonly list: PagedList<Item>;
	}

	const { list }: Props = $props();
	const button =
		'flex min-h-11 items-center gap-1.5 rounded-button border-[1.5px] border-line px-3 font-bold disabled:opacity-50';
</script>

{#if list.load === 'ready' && list.total > 0}
	<nav
		aria-label={t('admin.pager.label')}
		class="flex flex-wrap items-center justify-between gap-3"
	>
		<p class="text-sm text-ink-muted" aria-live="polite">
			{t('admin.pager.status', { page: list.page + 1, pages: list.pages, total: list.total })}
		</p>
		<div class="flex gap-2">
			<button
				type="button"
				class={button}
				disabled={list.page === 0}
				onclick={() => void list.goto(list.page - 1)}
			>
				<Icon name="chevronLeft" size="md" />
				{t('admin.pager.prev')}
			</button>
			<button
				type="button"
				class={button}
				disabled={list.page >= list.pages - 1}
				onclick={() => void list.goto(list.page + 1)}
			>
				{t('admin.pager.next')}
				<Icon name="chevronRight" size="md" />
			</button>
		</div>
	</nav>
{/if}
