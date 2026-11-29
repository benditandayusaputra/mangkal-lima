<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import { feedback } from './feedback.svelte';
	import Icon from './Icon.svelte';

	let dialog = $state<HTMLDialogElement>();

	const tone = $derived(feedback.current?.tone ?? 'success');
	const icon = $derived(feedback.current?.icon ?? (tone === 'success' ? 'check' : 'alert'));

	$effect(() => {
		if (feedback.current === undefined) dialog?.close();
		else if (dialog && !dialog.open) dialog.showModal();
	});
</script>

<dialog
	bind:this={dialog}
	aria-labelledby="judul-umpan-balik"
	onclose={() => {
		feedback.close();
	}}
	class="m-auto w-[calc(100%-2rem)] max-w-sm rounded-sheet bg-surface p-6 text-ink shadow-raised backdrop:bg-black/50"
>
	{#if feedback.current}
		<div class="flex flex-col items-center gap-4 text-center">
			<span
				aria-hidden="true"
				class="flex size-16 items-center justify-center rounded-full {tone === 'success'
					? 'bg-success-soft text-success'
					: 'bg-danger-soft text-danger'}"
			>
				<Icon name={icon} size="lg" />
			</span>
			<h2 id="judul-umpan-balik" class="text-2xl font-extrabold">{feedback.current.title}</h2>
			{#if feedback.current.body}
				<p class="text-lg text-ink-muted">{feedback.current.body}</p>
			{/if}
			<button
				type="button"
				class="flex min-h-14 w-full items-center justify-center rounded-button bg-brand text-lg font-bold text-on-brand hover:bg-brand-strong"
				onclick={() => {
					feedback.close();
				}}
			>
				{t('action.ok')}
			</button>
		</div>
	{/if}
</dialog>
