<script lang="ts">
	import { onMount } from 'svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { applyTheme, currentTheme } from '#lib/util/theme.ts';
	import Icon from './Icon.svelte';

	let dark = $state(false);

	onMount(() => {
		dark = currentTheme() === 'dark';
	});

	function toggle(): void {
		dark = !dark;
		applyTheme(dark ? 'dark' : 'light');
	}
</script>

<button
	type="button"
	aria-pressed={dark}
	aria-label={t('theme.dark')}
	title={t('theme.dark')}
	onclick={toggle}
	class="flex size-11 items-center justify-center rounded-xl text-ink hover:bg-canvas hover:text-brand"
>
	<Icon name={dark ? 'sun' : 'moon'} />
</button>
