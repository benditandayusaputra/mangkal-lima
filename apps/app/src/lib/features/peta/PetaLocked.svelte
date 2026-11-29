<script lang="ts">
	import { resolve } from '$app/paths';
	import { RETURN_QUERY } from '#lib/auth/return-to.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { previewCells } from './locked-preview.ts';

	interface Props {
		readonly checking: boolean;
	}

	const { checking }: Props = $props();

	const cells = previewCells();
	const PANEL_ROWS = 8;
	const button =
		'flex min-h-13 items-center justify-center gap-2 rounded-button px-5 font-bold no-underline';
</script>

<div class="relative mx-auto max-w-6xl p-3 lg:p-5">
	<div
		aria-hidden="true"
		inert
		class="grid gap-4 blur-[6px] select-none lg:grid-cols-[minmax(0,1fr)_380px]"
	>
		<div class="relative h-[70vh] min-h-[460px] overflow-hidden rounded-sheet bg-line-soft">
			<div class="absolute inset-x-3 top-3 h-28 rounded-sheet bg-surface shadow-raised"></div>
			<div class="absolute inset-0 grid grid-cols-12 gap-1 p-6 pt-36">
				{#each cells as cell, index (index)}
					<span class="rounded-md {cell}"></span>
				{/each}
			</div>
		</div>
		<div class="hidden flex-col gap-3 rounded-sheet bg-surface p-5 shadow-card lg:flex">
			{#each cells.slice(0, PANEL_ROWS) as cell, index (index)}
				<span class="flex items-center gap-3">
					<span class="size-8 rounded-lg {cell}"></span>
					<span class="h-3 flex-1 rounded-pill bg-line-soft"></span>
				</span>
			{/each}
		</div>
	</div>
	<div class="absolute inset-0 flex items-center justify-center p-5">
		{#if checking}
			<span
				role="status"
				class="flex items-center gap-2 rounded-pill bg-surface px-4 py-2 font-semibold shadow-raised"
			>
				<span
					aria-hidden="true"
					class="size-4 animate-spin rounded-full border-2 border-brand border-t-transparent"
				></span>
				{t('map.loading')}
			</span>
		{:else}
			<section
				aria-labelledby="peta-terkunci"
				class="flex max-w-md flex-col items-center gap-4 rounded-sheet bg-surface p-7 text-center shadow-raised"
			>
				<span
					aria-hidden="true"
					class="flex size-14 items-center justify-center rounded-2xl bg-brand-soft text-brand"
				>
					<Icon name="lock" size="lg" />
				</span>
				<h1 id="peta-terkunci" class="text-title">{t('map.locked.title')}</h1>
				<p class="text-ink-muted">{t('map.locked.body')}</p>
				<div class="flex w-full flex-col gap-3 sm:flex-row">
					<a
						href="{resolve('/(public)/masuk')}?{RETURN_QUERY.peta}"
						class="{button} flex-1 bg-brand text-on-brand shadow-raised hover:bg-brand-strong hover:text-on-brand"
					>
						<Icon name="fingerprint" />{t('nav.signIn')}
					</a>
					<a
						href={resolve('/(public)/daftar')}
						class="{button} flex-1 border-[1.5px] border-line text-ink hover:border-brand hover:text-brand"
					>
						<Icon name="userPlus" />{t('map.locked.register')}
					</a>
				</div>
			</section>
		{/if}
	</div>
</div>
