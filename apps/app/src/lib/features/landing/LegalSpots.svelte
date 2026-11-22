<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	interface Spot {
		readonly key: MessageKey;
		readonly icon: IconName;
	}

	const STAGGER_MS = 120;
	const groups: readonly {
		readonly art: string;
		readonly title: MessageKey;
		readonly heading: string;
		readonly badge: string;
		readonly spots: readonly Spot[];
	}[] = [
		{
			art: 'titik-dilarang',
			title: 'landing.legal.never',
			heading: 'text-danger',
			badge: 'bg-danger-soft text-danger',
			spots: [
				{ key: 'landing.legal.never1', icon: 'footpath' },
				{ key: 'landing.legal.never2', icon: 'road' },
				{ key: 'landing.legal.never3', icon: 'busStop' },
				{ key: 'landing.legal.never4', icon: 'bridge' },
				{ key: 'landing.legal.never5', icon: 'whistle' }
			]
		},
		{
			art: 'titik-boleh',
			title: 'landing.legal.allowed',
			heading: 'text-success',
			badge: 'bg-success-soft text-success',
			spots: [
				{ key: 'landing.legal.allowed1', icon: 'houses' },
				{ key: 'landing.legal.allowed2', icon: 'store' },
				{ key: 'landing.legal.allowed3', icon: 'tent' },
				{ key: 'landing.legal.allowed4', icon: 'key' }
			]
		}
	];
</script>

<section class="mx-auto flex max-w-6xl flex-col gap-10 px-5 py-16 md:py-24">
	<SectionHeading title={t('landing.legal.title')} lead={t('landing.legal.lead')} />
	<div class="grid gap-5 md:grid-cols-2">
		{#each groups as group, index (group.art)}
			<div
				use:reveal={index * STAGGER_MS}
				class="flex flex-col overflow-hidden rounded-3xl bg-surface shadow-card"
			>
				<img
					src="/ilustrasi/{group.art}.svg"
					alt=""
					width="460"
					height="244"
					loading="lazy"
					decoding="async"
					class="block h-auto w-full border-b border-line-soft"
				/>
				<div class="flex flex-col gap-4 p-5.5">
					<h3 class="text-title {group.heading}">{t(group.title)}</h3>
					<ul class="flex flex-col gap-3">
						{#each group.spots as spot (spot.key)}
							<li class="flex items-center gap-3.5 text-[17px] font-semibold">
								<span
									aria-hidden="true"
									class="flex size-10 flex-none items-center justify-center rounded-xl {group.badge}"
								>
									<Icon name={spot.icon} />
								</span>
								{t(spot.key)}
							</li>
						{/each}
					</ul>
				</div>
			</div>
		{/each}
	</div>
</section>
