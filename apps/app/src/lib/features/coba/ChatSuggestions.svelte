<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { dayLabel, jakartaDate } from '#lib/features/pedagang/format.ts';
	import { useSimSession } from './sim-session.svelte';
	import { DAY_TIP, dayKind } from './suggestions';

	interface Props {
		readonly onlocation: () => void;
	}

	const { onlocation }: Props = $props();
	const session = useSimSession();

	const date = $derived(session.clock ? jakartaDate(Date.parse(session.clock)) : undefined);

	interface Suggestion {
		readonly icon: IconName;
		readonly label: MessageKey;
		readonly run: () => void;
	}

	const suggestions: readonly Suggestion[] = [
		{
			icon: 'clock',
			label: 'coba.suggest.morning',
			run: () => void session.advance('MORNING')
		},
		{
			icon: 'pin',
			label: 'coba.suggest.location',
			run: () => {
				onlocation();
			}
		},
		{
			icon: 'mic',
			label: 'coba.suggest.voice',
			run: () => void session.sendVoiceSample(t('coba.in.voice'))
		}
	];
</script>

<section
	aria-labelledby="saran-simulasi"
	class="mt-4 flex flex-col gap-3 rounded-2xl border-[1.5px] border-dashed border-brand/40 bg-surface p-3.5"
>
	<h3 id="saran-simulasi" class="flex items-center gap-1.5 text-sm font-bold text-brand">
		<Icon name="sparkle" size="sm" />{t('coba.suggest.title')}
	</h3>
	{#if date}
		<p class="text-sm leading-relaxed text-ink-muted">
			<span class="font-bold text-ink">{dayLabel(date, true)}.</span>
			{t(DAY_TIP[dayKind(date)])}
		</p>
	{/if}
	<ul class="flex flex-wrap gap-2">
		{#each suggestions as suggestion (suggestion.label)}
			<li>
				<button
					type="button"
					disabled={session.busy}
					onclick={suggestion.run}
					class="flex min-h-10 items-center gap-1.5 rounded-pill border-[1.5px] border-brand bg-brand-soft px-3 text-sm font-bold text-brand hover:bg-brand hover:text-on-brand disabled:opacity-50"
				>
					<Icon name={suggestion.icon} size="sm" />{t(suggestion.label)}
				</button>
			</li>
		{/each}
	</ul>
</section>
