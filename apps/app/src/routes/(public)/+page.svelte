<script lang="ts">
	import ClosingCta from '#lib/features/landing/ClosingCta.svelte';
	import ValidationSection from '#lib/features/landing/ValidationSection.svelte';
	import HeatPreview from '#lib/features/landing/HeatPreview.svelte';
	import HowItWorks from '#lib/features/landing/HowItWorks.svelte';
	import LandingHero from '#lib/features/landing/LandingHero.svelte';
	import ProblemSection from '#lib/features/landing/ProblemSection.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('app.name')}</title>
	<meta name="description" content={t('app.description')} />
</svelte:head>

<LandingHero />
<ProblemSection />
<HowItWorks />
<HeatPreview />
<ValidationSection />
<ClosingCta />
