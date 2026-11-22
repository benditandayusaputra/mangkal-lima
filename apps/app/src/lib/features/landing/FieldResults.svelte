<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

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
	<div class="mx-auto flex max-w-6xl flex-col gap-7 px-5 py-14">
		<div class="flex flex-col gap-1.5">
			<span class="text-sm font-extrabold tracking-widest text-brand uppercase">
				{t('landing.results.eyebrow')}
			</span>
			<h2 class="text-[clamp(26px,4vw,36px)] font-extrabold tracking-tight">
				{t('landing.results.title')}
			</h2>
		</div>
		<ol class="grid gap-4 md:grid-cols-3">
			{#each milestones as milestone (milestone.when)}
				<li class="relative flex gap-3.5 rounded-3xl bg-canvas p-5">
					<span
						aria-hidden="true"
						class="flex size-12 flex-none items-center justify-center rounded-2xl {milestone.upcoming
							? 'bg-accent-soft text-ink'
							: 'bg-brand text-on-brand'}"
					>
						<Icon name={milestone.icon} size="lg" />
					</span>
					<span class="flex flex-col gap-0.5">
						<span class="text-sm font-extrabold text-brand">{t(milestone.when)}</span>
						<span class="text-lg leading-snug font-bold">{t(milestone.what)}</span>
					</span>
				</li>
			{/each}
		</ol>
		<div class="flex flex-col gap-2.5">
			<h3 class="text-sm font-extrabold text-ink-muted">{t('landing.results.measured')}</h3>
			<ul class="flex flex-wrap gap-2">
				{#each measures as measure (measure)}
					<li
						class="rounded-pill border-[1.5px] border-line bg-surface px-3.5 py-1.5 text-sm font-bold"
					>
						{t(measure)}
					</li>
				{/each}
			</ul>
		</div>
	</div>
</section>
