<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	const STAGGER_MS = 120;
	const steps = [
		{
			art: 'keluarga',
			tone: 'bg-art-blush',
			title: 'landing.step1.title',
			body: 'landing.step1.body'
		},
		{
			art: 'pagi',
			tone: 'bg-art-mint',
			title: 'landing.step2.title',
			body: 'landing.step2.body'
		},
		{
			art: 'lapor',
			tone: 'bg-art-sun',
			title: 'landing.step3.title',
			body: 'landing.step3.body'
		}
	] as const;
</script>

<section class="bg-surface">
	<div class="mx-auto flex max-w-6xl flex-col gap-10 px-5 py-16 md:py-24">
		<SectionHeading title={t('landing.steps.title')} lead={t('landing.steps.lead')} />
		<ol class="grid gap-5 md:grid-cols-3">
			{#each steps as step, index (step.art)}
				<li
					use:reveal={index * STAGGER_MS}
					class="flex flex-col overflow-hidden rounded-3xl bg-surface shadow-card"
				>
					<div class="relative px-4 pt-12 {step.tone}">
						<span
							aria-hidden="true"
							class="absolute top-4 left-4 flex size-9 items-center justify-center rounded-xl bg-surface text-lg font-bold text-brand shadow-card"
						>
							{index + 1}
						</span>
						<img
							src="/ilustrasi/{step.art}.svg"
							alt=""
							width="360"
							height="220"
							loading="lazy"
							decoding="async"
							class="block h-auto w-full"
						/>
					</div>
					<div class="flex flex-col gap-2 px-5.5 pt-5 pb-6">
						<h3 class="text-title">{t(step.title)}</h3>
						<p class="leading-relaxed text-ink-muted">{t(step.body)}</p>
					</div>
				</li>
			{/each}
		</ol>
	</div>
</section>
