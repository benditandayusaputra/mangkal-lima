<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { dayLabel, greeting, jakartaDate } from './format';

	interface Props {
		readonly now: number;
		readonly displayName: string | undefined;
		readonly offline: boolean;
	}

	const { now, displayName, offline }: Props = $props();
</script>

<header
	class="flex flex-col gap-5 px-5 pt-5 pb-12 text-on-brand md:mx-4 md:rounded-sheet {offline
		? 'bg-ink-subtle'
		: 'bg-brand'}"
>
	<div class="flex items-center justify-between gap-3">
		<span class="flex items-center gap-2 text-xl font-extrabold tracking-tight lowercase">
			<img src="/logo-mark.png" alt="" width="30" height="30" />{t('app.name')}
		</span>
		<span
			class="flex items-center gap-1.5 rounded-pill bg-brand-strong px-3 py-1 text-base font-bold"
		>
			<Icon name="clock" size="sm" />{dayLabel(jakartaDate(now))}
		</span>
	</div>
	<h1 class="flex flex-col">
		<span class="text-xl text-on-brand-muted">{greeting(now)}</span>
		<span class="text-[30px] leading-tight font-extrabold tracking-tight">
			{displayName ?? t('vendor.greeting.fallback')}
		</span>
	</h1>
</header>
