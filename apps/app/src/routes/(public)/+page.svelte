<script lang="ts">
	import ClosingCta from '#lib/features/landing/ClosingCta.svelte';
	import FieldResults from '#lib/features/landing/FieldResults.svelte';
	import HowItWorks from '#lib/features/landing/HowItWorks.svelte';
	import LandingHero from '#lib/features/landing/LandingHero.svelte';
	import LegalSpots from '#lib/features/landing/LegalSpots.svelte';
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
<LegalSpots />
<FieldResults />
<ClosingCta />
