<script lang="ts" module>
	const SIZES = { sm: 16, md: 18, base: 20, lg: 26 } as const;
	export type IconSize = keyof typeof SIZES;
</script>

<script lang="ts">
	import { ICON_PATHS, type IconName } from './icons';

	interface Props {
		readonly name: IconName;
		readonly size?: IconSize;
		readonly class?: string;
	}

	const { name, size = 'base', class: className = '' }: Props = $props();
</script>

<svg
	aria-hidden="true"
	width={SIZES[size]}
	height={SIZES[size]}
	viewBox="0 0 24 24"
	fill="none"
	stroke="currentColor"
	stroke-width="2.2"
	stroke-linecap="round"
	stroke-linejoin="round"
	class="flex-none {className}"
>
	{#each ICON_PATHS[name] as path (path)}
		<path d={path} />
	{/each}
</svg>
