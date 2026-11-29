<script lang="ts">
	import { onMount, type Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	interface Props {
		readonly title: string;
		readonly error: MessageKey | undefined;
		readonly busy: boolean;
		readonly dirty: boolean;
		readonly onsubmit: () => void;
		readonly oncancel: () => void;
		readonly children: Snippet;
	}

	const { title, error, busy, dirty, onsubmit, oncancel, children }: Props = $props();

	let dialog = $state<HTMLDialogElement>();
	let confirming = $state(false);

	onMount(() => {
		dialog?.showModal();
	});

	function submit(event: SubmitEvent): void {
		event.preventDefault();
		onsubmit();
	}

	function requestClose(): void {
		if (busy) return;
		if (dirty) confirming = true;
		else oncancel();
	}

	const button = 'flex min-h-11 items-center justify-center gap-2 rounded-button px-5 font-bold';
</script>

<dialog
	bind:this={dialog}
	aria-labelledby="judul-form-admin"
	oncancel={(event) => {
		event.preventDefault();
		requestClose();
	}}
	onclick={(event) => {
		if (event.target === dialog) requestClose();
	}}
	class="m-auto max-h-[90dvh] w-[calc(100%-2rem)] max-w-2xl overflow-hidden rounded-sheet bg-surface p-0 text-ink shadow-raised backdrop:bg-black/50"
>
	<form class="flex max-h-[90dvh] flex-col" novalidate onsubmit={submit}>
		<div class="flex items-center justify-between gap-3 border-b border-line-soft px-6 py-4">
			<h2 id="judul-form-admin" class="text-title">{title}</h2>
			<button
				type="button"
				aria-label={t('vendor.sheet.close')}
				class="flex size-10 items-center justify-center rounded-full bg-canvas hover:bg-line-soft"
				onclick={requestClose}
			>
				<Icon name="close" />
			</button>
		</div>
		<div class="grid gap-x-4 gap-y-5 overflow-y-auto px-6 py-5 md:grid-cols-2">
			{@render children()}
		</div>
		<div class="flex flex-col gap-3 border-t border-line-soft px-6 py-4">
			{#if error}
				<p role="alert" class="font-bold text-danger">{t(error)}</p>
			{/if}
			{#if confirming}
				<div role="alertdialog" aria-labelledby="buang-perubahan" class="flex flex-col gap-3">
					<p id="buang-perubahan" class="flex items-center gap-2 font-bold">
						<Icon name="alert" class="text-danger" />{t('admin.form.discardTitle')}
					</p>
					<div class="flex flex-col gap-2 sm:flex-row sm:justify-end">
						<button
							type="button"
							class="{button} border-[1.5px] border-line hover:border-brand"
							onclick={() => (confirming = false)}
						>
							{t('admin.form.keepEditing')}
						</button>
						<button type="button" class="{button} bg-danger text-on-brand" onclick={oncancel}>
							{t('admin.form.discard')}
						</button>
					</div>
				</div>
			{:else}
				<div class="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
					<button
						type="button"
						class="{button} border-[1.5px] border-line hover:border-brand"
						onclick={requestClose}
					>
						{t('admin.action.cancel')}
					</button>
					<button
						type="submit"
						disabled={busy}
						class="{button} bg-brand text-on-brand hover:bg-brand-strong disabled:opacity-60"
					>
						{#if busy}
							<span
								aria-hidden="true"
								class="size-4 animate-spin rounded-full border-2 border-on-brand border-t-transparent"
							></span>
						{/if}
						{busy ? t('admin.action.saving') : t('admin.action.save')}
					</button>
				</div>
			{/if}
		</div>
	</form>
</dialog>
