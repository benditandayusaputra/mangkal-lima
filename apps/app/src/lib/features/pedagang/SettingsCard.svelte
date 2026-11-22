<script lang="ts">
	import type { Snippet } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';
	import type { SaveState } from './settings-state.svelte';
	import { TONE_BADGE, type Tone } from './tones';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly tone: Tone;
		readonly title: string;
		readonly save: SaveState;
		readonly children: Snippet;
	}

	const { id, icon, tone, title, save, children }: Props = $props();
</script>

<section aria-labelledby={id} class="flex flex-col gap-3.5 rounded-3xl bg-surface p-5 shadow-card">
	<div class="flex items-center gap-3">
		<span
			aria-hidden="true"
			class="flex size-11 flex-none items-center justify-center rounded-xl {TONE_BADGE[tone]}"
		>
			<Icon name={icon} />
		</span>
		<h2 {id} class="text-[23px] font-extrabold">{title}</h2>
	</div>
	{@render children()}
	{#if save === 'saved'}
		<p role="status" class="font-bold text-success">{t('vendor.settings.saved')}</p>
	{:else if save === 'failed'}
		<p role="alert" class="text-danger">{t('errors.generic')}</p>
	{/if}
</section>
