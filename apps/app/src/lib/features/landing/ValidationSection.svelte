<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	const STAGGER_MS = 110;
	const checks = [
		{ icon: 'up', title: 'landing.results.hitRate', body: 'landing.results.hitRateBody' },
		{ icon: 'list', title: 'landing.results.ranking', body: 'landing.results.rankingBody' },
		{ icon: 'users', title: 'landing.results.elderly', body: 'landing.results.elderlyBody' },
		{ icon: 'clipboard', title: 'landing.results.reports', body: 'landing.results.reportsBody' }
	] as const;
</script>

<section class="bg-surface">
	<div class="mx-auto flex max-w-6xl flex-col gap-10 px-5 py-16 md:py-24">
		<SectionHeading title={t('landing.results.title')} lead={t('landing.results.lead')} />
		<ul class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
			{#each checks as check, index (check.title)}
				<li
					use:reveal={index * STAGGER_MS}
					class="flex flex-col gap-4 rounded-3xl bg-canvas p-6 transition-shadow hover:shadow-card"
				>
					<span
						aria-hidden="true"
						class="flex size-12 items-center justify-center rounded-2xl bg-brand text-on-brand"
					>
						<Icon name={check.icon} size="lg" />
					</span>
					<span class="flex flex-col gap-1.5">
						<span class="text-lg leading-snug font-bold text-balance">{t(check.title)}</span>
						<span class="leading-relaxed text-ink-muted">{t(check.body)}</span>
					</span>
				</li>
			{/each}
		</ul>
	</div>
</section>
