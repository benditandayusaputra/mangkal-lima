<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { PagedLoad } from './paged.svelte';

	interface Props {
		readonly load: PagedLoad;
		readonly empty: boolean;
		readonly emptyText?: string;
		readonly boxed?: boolean;
		readonly onretry: () => void;
		readonly children: Snippet;
	}

	const {
		load,
		empty,
		emptyText = t('admin.empty'),
		boxed = false,
		onretry,
		children
	}: Props = $props();
</script>

{#if load === 'loading'}
	<p class="sr-only" role="status">{t('admin.loading')}</p>
	<div aria-hidden="true" class="flex flex-col gap-2">
		<div class="h-10 animate-pulse rounded-xl bg-canvas"></div>
		<div class="h-10 animate-pulse rounded-xl bg-canvas"></div>
		<div class="h-10 animate-pulse rounded-xl bg-canvas"></div>
	</div>
{:else if load === 'error'}
	<div role="alert" class="flex flex-wrap items-center gap-3">
		<p class="font-bold text-danger">{t('errors.generic')}</p>
		<button
			type="button"
			class="flex min-h-11 items-center gap-2 rounded-button border-[1.5px] border-line px-4 font-bold"
			onclick={onretry}
		>
			<Icon name="refresh" size="md" />
			{t('action.retry')}
		</button>
	</div>
{:else if empty}
	<p class="text-ink-muted {boxed ? 'rounded-card bg-surface p-5 shadow-card' : ''}">{emptyText}</p>
{:else}
	{@render children()}
{/if}
