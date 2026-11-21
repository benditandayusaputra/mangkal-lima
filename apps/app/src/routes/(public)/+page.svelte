<script lang="ts">
	import FieldResults from '#lib/features/landing/FieldResults.svelte';
	import HowItWorks from '#lib/features/landing/HowItWorks.svelte';
	import LandingHero from '#lib/features/landing/LandingHero.svelte';
	import LegalSpots from '#lib/features/landing/LegalSpots.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('app.name')}</title>
	<meta name="description" content={t('app.description')} />
</svelte:head>

<LandingHero />

<section class="mx-auto max-w-6xl px-5 pt-12 pb-6">
	<div class="flex flex-col gap-3 rounded-[28px] bg-surface p-7 shadow-card">
		<h2 class="text-sm font-extrabold tracking-widest text-danger uppercase">
			{t('landing.problem.eyebrow')}
		</h2>
		<p class="text-[clamp(24px,3.6vw,34px)] leading-tight font-extrabold tracking-tight">
			{t('landing.problem.text')}
		</p>
	</div>
</section>

<HowItWorks />
<LegalSpots />
<FieldResults />
