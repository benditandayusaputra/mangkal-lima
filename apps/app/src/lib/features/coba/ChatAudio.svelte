<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly url: string;
		readonly durationMs: number | undefined;
	}

	const { url, durationMs }: Props = $props();

	const MS_PER_SECOND = 1000;
	const SECONDS_PER_MINUTE = 60;
	const SECOND_DIGITS = 2;

	let player = $state<HTMLAudioElement>();
	let playing = $state(false);
	let failed = $state(false);

	const length = $derived.by(() => {
		const seconds = Math.round((durationMs ?? 0) / MS_PER_SECOND);
		const rest = String(seconds % SECONDS_PER_MINUTE).padStart(SECOND_DIGITS, '0');
		return `${String(Math.floor(seconds / SECONDS_PER_MINUTE))}:${rest}`;
	});

	async function toggle(): Promise<void> {
		if (player === undefined) return;
		if (playing) {
			player.pause();
			return;
		}
		try {
			await player.play();
		} catch {
			failed = true;
		}
	}
</script>

<div class="flex items-center gap-3 px-3 py-2.5">
	<button
		type="button"
		aria-label={playing ? t('coba.audio.pause') : t('coba.audio.play')}
		onclick={toggle}
		class="flex size-10 flex-none items-center justify-center rounded-full bg-brand text-on-brand"
	>
		<Icon name={playing ? 'pause' : 'play'} />
	</button>
	<svg viewBox="0 0 96 20" aria-hidden="true" class="h-5 flex-1 text-brand-bright">
		<path
			d="M2 6v8M10 3v14M18 5v10M26 1v18M34 4v12M42 2v16M50 6v8M58 3v14M66 7v6M74 4v12M82 5v10M90 7v6"
			stroke="currentColor"
			stroke-width="4"
			stroke-linecap="round"
		/>
	</svg>
	<span class="text-sm font-semibold text-ink-muted tabular-nums">{length}</span>
	<audio
		bind:this={player}
		src={url}
		preload="none"
		onplay={() => (playing = true)}
		onpause={() => (playing = false)}
		onended={() => (playing = false)}
		onerror={() => (failed = true)}
	></audio>
</div>
{#if failed}
	<p class="px-3 pb-2.5 text-sm text-danger">{t('coba.audio.failed')}</p>
{/if}
