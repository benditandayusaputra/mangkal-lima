<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly title: string;
		readonly body: string;
	}

	const { title, body }: Props = $props();
</script>

<section
	role="status"
	class="flex flex-col items-center gap-4 rounded-[28px] bg-surface p-7 text-center shadow-card"
>
	<span
		aria-hidden="true"
		class="flex size-20 items-center justify-center rounded-full bg-brand-soft text-brand-bright"
	>
		<Icon name="check" size="lg" />
	</span>
	<h1 class="text-[30px] leading-tight font-extrabold tracking-tight">{title}</h1>
	<p class="text-ink">{body}</p>
	<a
		href={resolve('/(vendor)/p')}
		class="flex min-h-15 w-full items-center justify-center rounded-button bg-brand font-bold text-on-brand no-underline hover:text-on-brand"
	>
		{t('vendor.thanks.back')}
	</a>
</section>
