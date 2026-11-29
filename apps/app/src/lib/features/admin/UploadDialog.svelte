<script lang="ts">
	import { onMount } from 'svelte';
	import { asset } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { importInterviews, type ImportResult } from './admin-api';

	interface Props {
		readonly onclose: () => void;
		readonly onimported: (result: ImportResult) => void;
	}

	const { onclose, onimported }: Props = $props();

	const MAX_BYTES = 2_097_152;

	let dialog = $state<HTMLDialogElement>();
	let files = $state<FileList>();
	let busy = $state(false);
	let error = $state<MessageKey>();
	const file = $derived(files?.[0]);

	onMount(() => {
		dialog?.showModal();
	});

	async function upload(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (file === undefined) return;
		error = undefined;
		if (file.size > MAX_BYTES) {
			error = 'admin.eval.tooLarge';
			return;
		}
		busy = true;
		try {
			onimported(await importInterviews(file));
		} catch {
			error = 'errors.generic';
		} finally {
			busy = false;
		}
	}

	function close(): void {
		if (!busy) onclose();
	}

	const button = 'flex min-h-11 items-center justify-center gap-2 rounded-button px-5 font-bold';
</script>

<dialog
	bind:this={dialog}
	aria-labelledby="judul-unggah"
	oncancel={(event) => {
		event.preventDefault();
		close();
	}}
	class="m-auto w-[calc(100%-2rem)] max-w-lg rounded-sheet bg-surface p-0 text-ink shadow-raised backdrop:bg-black/50"
>
	<form class="flex flex-col" onsubmit={upload}>
		<div class="flex items-center justify-between gap-3 border-b border-line-soft px-6 py-4">
			<h2 id="judul-unggah" class="text-title">{t('admin.eval.upload')}</h2>
			<button
				type="button"
				aria-label={t('vendor.sheet.close')}
				class="flex size-10 items-center justify-center rounded-full bg-canvas hover:bg-line-soft"
				onclick={close}
			>
				<Icon name="close" />
			</button>
		</div>
		<div class="flex flex-col gap-4 px-6 py-5">
			<input
				id="berkas-wawancara"
				type="file"
				accept=".csv,text/csv"
				required
				bind:files
				class="peer sr-only"
			/>
			<label
				for="berkas-wawancara"
				class="flex cursor-pointer flex-col items-center gap-2 rounded-card border-2 border-dashed border-line bg-canvas p-6 text-center peer-focus-visible:outline-3 peer-focus-visible:outline-focus hover:border-brand"
			>
				<span
					aria-hidden="true"
					class="flex size-14 items-center justify-center rounded-2xl bg-brand-soft text-brand"
				>
					<Icon name="upload" size="lg" />
				</span>
				<span class="font-bold">{file ? file.name : t('admin.eval.file')}</span>
				<span class="text-sm text-ink-muted">{t('admin.eval.fileHint')}</span>
			</label>

			<a
				href={asset('templat/wawancara.csv')}
				download="wawancara-template.csv"
				class="flex items-center gap-1.5 self-start text-sm font-bold"
			>
				<Icon name="download" size="sm" />{t('admin.eval.template')}
			</a>
			{#if error}
				<p role="alert" class="font-bold text-danger">{t(error)}</p>
			{/if}
		</div>
		<div
			class="flex flex-col-reverse gap-2 border-t border-line-soft px-6 py-4 sm:flex-row sm:justify-end"
		>
			<button
				type="button"
				class="{button} border-[1.5px] border-line hover:border-brand"
				onclick={close}
			>
				{t('admin.action.cancel')}
			</button>
			<button
				type="submit"
				disabled={busy || file === undefined}
				class="{button} bg-brand text-on-brand hover:bg-brand-strong disabled:opacity-50"
			>
				{#if busy}
					<span
						aria-hidden="true"
						class="size-4 animate-spin rounded-full border-2 border-on-brand border-t-transparent"
					></span>
				{/if}
				{busy ? t('admin.eval.uploading') : t('admin.eval.uploadSubmit')}
			</button>
		</div>
	</form>
</dialog>
