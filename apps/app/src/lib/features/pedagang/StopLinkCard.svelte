<script lang="ts">
	import type { ResolvedPathname } from '$app/types';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { TONE_BADGE, type Tone } from './tones';

	interface Props {
		readonly href: ResolvedPathname;
		readonly icon: IconName;
		readonly tone: Tone;
		readonly caption: string;
		readonly title: string;
	}

	const { href, icon, tone, caption, title }: Props = $props();
</script>

<a
	{href}
	class="flex min-h-19 items-center gap-3.5 rounded-[20px] bg-surface p-4 text-ink no-underline shadow-card hover:text-ink"
>
	<span
		aria-hidden="true"
		class="flex size-12 flex-none items-center justify-center rounded-xl {TONE_BADGE[tone]}"
	>
		<Icon name={icon} />
	</span>
	<span class="flex flex-1 flex-col">
		<span class="text-lg text-ink-muted">{caption}</span>
		<span class="font-bold first-letter:uppercase">{title}</span>
	</span>
	<Icon name="chevronRight" class="text-ink-subtle" />
</a>
