<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	let dialog = $state<HTMLDialogElement>();

	const stored: readonly MessageKey[] = [
		'privacy.stored.profile',
		'privacy.stored.home',
		'privacy.stored.phone',
		'privacy.stored.age',
		'privacy.stored.reports'
	];
</script>

<button
	type="button"
	class="flex min-h-11 items-center gap-1.5 self-start font-bold text-brand underline-offset-4 hover:underline"
	aria-haspopup="dialog"
	onclick={() => dialog?.showModal()}
>
	<Icon name="shield" size="md" />{t('companion.form.privacyLink')}
</button>

<dialog
	bind:this={dialog}
	aria-labelledby="judul-data-disimpan"
	class="m-auto max-h-[85dvh] w-[calc(100%-2rem)] max-w-lg overflow-y-auto rounded-sheet bg-surface p-6 text-ink shadow-raised backdrop:bg-black/50"
>
	<div class="flex flex-col gap-4">
		<div class="flex items-start justify-between gap-3">
			<h2 id="judul-data-disimpan" class="text-title">{t('privacy.stored.title')}</h2>
			<button
				type="button"
				aria-label={t('vendor.sheet.close')}
				class="flex size-10 flex-none items-center justify-center rounded-full bg-canvas hover:bg-line-soft"
				onclick={() => dialog?.close()}
			>
				<Icon name="close" />
			</button>
		</div>
		<ul class="flex flex-col gap-2.5">
			{#each stored as key (key)}
				<li class="flex items-start gap-2.5">
					<Icon name="check" size="md" class="mt-0.5 text-success" />{t(key)}
				</li>
			{/each}
		</ul>
		<div class="flex flex-col gap-1 rounded-card bg-canvas p-4">
			<h3 class="font-bold">{t('privacy.notStored.title')}</h3>
			<p class="text-ink-muted">{t('privacy.notStored.body')}</p>
		</div>
		<p class="text-sm text-ink-muted">{t('privacy.why.never')}</p>
		<div class="flex flex-col gap-2 sm:flex-row-reverse">
			<button
				type="button"
				class="flex min-h-12 flex-1 items-center justify-center rounded-button bg-brand px-4 font-bold text-on-brand hover:bg-brand-strong"
				onclick={() => dialog?.close()}
			>
				{t('companion.form.privacyBack')}
			</button>
			<a
				href={resolve('/(public)/privasi')}
				target="_blank"
				rel="noopener"
				class="flex min-h-12 flex-1 items-center justify-center gap-1.5 rounded-button border-[1.5px] border-line px-4 font-bold text-ink hover:border-brand hover:text-brand"
			>
				{t('companion.form.privacyFull')}
			</a>
		</div>
	</div>
</dialog>
