<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { useSimSession } from './sim-session.svelte';

	interface Props {
		readonly onlocation: () => void;
	}

	const { onlocation }: Props = $props();
	const session = useSimSession();

	let draft = $state('');

	const MAX_LENGTH = 500;
	const round =
		'flex size-11 flex-none items-center justify-center rounded-full disabled:opacity-50';

	function submit(event: SubmitEvent): void {
		event.preventDefault();
		const text = draft.trim();
		if (text === '') return;
		draft = '';
		void session.sendText(text);
	}
</script>

<form onsubmit={submit} class="flex items-center gap-2 border-t border-line-soft bg-surface p-2.5">
	<label class="sr-only" for="sim-draft">{t('coba.composer.label')}</label>
	<input
		id="sim-draft"
		bind:value={draft}
		maxlength={MAX_LENGTH}
		autocomplete="off"
		placeholder={t('coba.composer.placeholder')}
		disabled={session.busy}
		class="min-h-11 min-w-0 flex-1 rounded-pill bg-canvas px-4 text-[15px] text-ink placeholder:text-ink-muted"
	/>
	{#if draft.trim() === ''}
		<button
			type="button"
			aria-label={t('coba.composer.location')}
			disabled={session.busy}
			onclick={onlocation}
			class="{round} bg-canvas text-brand"
		>
			<Icon name="pin" />
		</button>
		<button
			type="button"
			aria-label={t('coba.composer.voice')}
			disabled={session.busy}
			onclick={() => {
				void session.sendVoiceSample(t('coba.in.voice'));
			}}
			class="{round} bg-brand text-on-brand"
		>
			<Icon name="mic" />
		</button>
	{:else}
		<button
			type="submit"
			aria-label={t('coba.composer.send')}
			disabled={session.busy}
			class="{round} bg-brand text-on-brand"
		>
			<Icon name="send" />
		</button>
	{/if}
</form>
