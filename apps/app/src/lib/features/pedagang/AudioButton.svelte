<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { fetchAudioUrl } from './vendor-api';

	interface Props {
		readonly variant?: 'soft' | 'accent';
	}

	const { variant = 'soft' }: Props = $props();

	type AudioState = 'idle' | 'loading' | 'playing' | 'error';

	let player = $state<HTMLAudioElement>();
	let audio = $state<AudioState>('idle');

	async function toggle(): Promise<void> {
		if (player === undefined) return;
		if (audio === 'playing') {
			player.pause();
			audio = 'idle';
			return;
		}
		audio = 'loading';
		try {
			if (player.src === '') player.src = await fetchAudioUrl();
			await player.play();
			audio = 'playing';
		} catch {
			player.removeAttribute('src');
			audio = 'error';
		}
	}

	const label = $derived(
		audio === 'playing'
			? t('vendor.audio.stop')
			: audio === 'loading'
				? t('vendor.audio.loading')
				: t('vendor.audio.play')
	);
</script>

<button
	type="button"
	class="flex min-h-15.5 w-full items-center justify-center gap-2.5 rounded-button text-[21px] font-bold {variant ===
	'accent'
		? 'bg-accent text-on-accent'
		: 'bg-brand-soft text-brand'}"
	aria-busy={audio === 'loading'}
	onclick={() => void toggle()}
>
	<Icon name="speaker" />{label}
</button>
<audio bind:this={player} preload="none" onended={() => (audio = 'idle')}></audio>
<p role="status" class="text-base text-danger empty:hidden">
	{audio === 'error' ? t('vendor.audio.error') : ''}
</p>
