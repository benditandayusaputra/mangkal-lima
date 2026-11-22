<script lang="ts">
	import type { Snippet } from 'svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	interface Props {
		readonly title: string;
		readonly error: MessageKey | undefined;
		readonly busy: boolean;
		readonly onsubmit: () => void;
		readonly oncancel: () => void;
		readonly children: Snippet;
	}

	const { title, error, busy, onsubmit, oncancel, children }: Props = $props();

	function submit(event: SubmitEvent): void {
		event.preventDefault();
		onsubmit();
	}
</script>

<form
	class="flex flex-col gap-4 rounded-card border-[1.5px] border-brand-tint bg-canvas p-4"
	novalidate
	onsubmit={submit}
>
	<h3 class="font-bold">{title}</h3>
	<div class="grid gap-4 md:grid-cols-2">
		{@render children()}
	</div>
	{#if error}
		<p role="alert" class="font-bold text-danger">{t(error)}</p>
	{/if}
	<div class="flex gap-2">
		<button
			type="submit"
			disabled={busy}
			class="flex min-h-11 items-center rounded-button bg-brand px-5 font-bold text-on-brand"
		>
			{busy ? t('admin.action.saving') : t('admin.action.save')}
		</button>
		<button
			type="button"
			class="flex min-h-11 items-center rounded-button border-[1.5px] border-line px-5 font-bold"
			onclick={oncancel}
		>
			{t('admin.action.cancel')}
		</button>
	</div>
</form>
