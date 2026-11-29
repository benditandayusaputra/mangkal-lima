<script lang="ts">
	import '../app.css';
	import { afterNavigate } from '$app/navigation';
	import { focusPageHeading } from '#lib/a11y/focus.ts';
	import FeedbackDialog from '#lib/components/FeedbackDialog.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import type { LayoutProps } from './$types';

	const { children }: LayoutProps = $props();
	let status = $state('');

	afterNavigate(({ type }) => {
		if (type !== 'enter') focusPageHeading(document);
	});
</script>

<svelte:window
	onoffline={() => (status = t('status.offline'))}
	ononline={() => (status = t('status.online'))}
/>

<a
	href="#main"
	class="sr-only rounded-button bg-surface p-3 font-semibold focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50"
>
	{t('a11y.skipLink')}
</a>

{@render children()}

<FeedbackDialog />

<div role="status" aria-live="polite" class="sr-only">{status}</div>
