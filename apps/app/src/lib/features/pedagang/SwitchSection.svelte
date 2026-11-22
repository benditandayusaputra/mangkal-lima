<script lang="ts">
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';
	import SettingsCard from './SettingsCard.svelte';
	import type { SaveState } from './settings-state.svelte';
	import type { Tone } from './tones';

	interface Props {
		readonly id: string;
		readonly icon: IconName;
		readonly tone: Tone;
		readonly title: string;
		readonly hint: string;
		readonly checked: boolean;
		readonly save: SaveState;
		readonly ontoggle: (checked: boolean) => void;
	}

	const { id, icon, tone, title, hint, checked, save, ontoggle }: Props = $props();
</script>

<SettingsCard {id} {icon} {tone} {title} {save}>
	<p class="text-ink-subtle" id="{id}-hint">{hint}</p>
	<button
		type="button"
		role="switch"
		aria-checked={checked}
		aria-labelledby={id}
		aria-describedby="{id}-hint"
		disabled={save === 'busy'}
		class="flex min-h-15.5 items-center justify-between rounded-button px-4 text-[21px] font-bold {checked
			? 'bg-brand-soft text-brand'
			: 'bg-canvas text-ink-subtle'}"
		onclick={() => {
			ontoggle(!checked);
		}}
	>
		{checked ? t('vendor.settings.on') : t('vendor.settings.off')}
		<span
			aria-hidden="true"
			class="flex h-8 w-14 items-center rounded-pill p-1 {checked
				? 'justify-end bg-brand-bright'
				: 'justify-start bg-on-ink-muted'}"
		>
			<span class="size-6 rounded-full bg-surface"></span>
		</span>
	</button>
</SettingsCard>
