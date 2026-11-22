<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	const STAGGER_MS = 110;
	const milestones = [
		{
			icon: 'users',
			when: 'landing.results.step1.when',
			what: 'landing.results.step1.what',
			upcoming: false
		},
		{
			icon: 'cart',
			when: 'landing.results.step2.when',
			what: 'landing.results.step2.what',
			upcoming: false
		},
		{
			icon: 'clipboard',
			when: 'landing.results.step3.when',
			what: 'landing.results.step3.what',
			upcoming: true
		}
	] as const;
	const measures = [
		'landing.results.hitRate',
		'landing.results.elderly',
		'landing.results.replied',
		'landing.results.pilots'
	] as const;
</script>

<section class="bg-surface">
	<div class="mx-auto flex max-w-6xl flex-col gap-10 px-5 py-16 md:py-24">
		<SectionHeading title={t('landing.results.title')} lead={t('landing.results.lead')} />
		<ol class="grid gap-4 md:grid-cols-3">
			{#each milestones as milestone, index (milestone.when)}
				<li
					use:reveal={index * STAGGER_MS}
					class="flex items-start gap-4 rounded-3xl bg-canvas p-5.5"
				>
					<span
						aria-hidden="true"
						class="flex size-12 flex-none items-center justify-center rounded-2xl {milestone.upcoming
							? 'bg-accent-soft text-ink'
							: 'bg-brand text-on-brand'}"
					>
						<Icon name={milestone.icon} size="lg" />
					</span>
					<span class="flex flex-col gap-1">
						<span class="text-sm font-semibold text-brand">{t(milestone.when)}</span>
						<span class="text-lg leading-snug font-bold text-balance">{t(milestone.what)}</span>
					</span>
				</li>
			{/each}
		</ol>
		<div use:reveal class="flex flex-col gap-3">
			<h3 class="text-base font-bold text-ink-muted">{t('landing.results.measured')}</h3>
			<ul class="flex flex-wrap gap-2">
				{#each measures as measure (measure)}
					<li
						class="rounded-pill border-[1.5px] border-line bg-surface px-3 py-1.5 text-sm font-semibold"
					>
						{t(measure)}
					</li>
				{/each}
			</ul>
		</div>
	</div>
</section>
