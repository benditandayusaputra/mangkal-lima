<script lang="ts">
	import InfoSection from '#lib/features/landing/InfoSection.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	type Source = 'osm' | 'foursquare' | 'overture' | 'weather' | 'reports';
	type Step = 'crowd' | 'time' | 'rivals' | 'weather' | 'reports';

	const SOURCES: readonly Source[] = ['osm', 'foursquare', 'overture', 'weather', 'reports'];
	const STEPS: readonly Step[] = ['crowd', 'time', 'rivals', 'weather', 'reports'];
	const LIMITS: readonly MessageKey[] = [
		'aboutData.limits.places',
		'aboutData.limits.hours',
		'aboutData.limits.labels',
		'aboutData.limits.promise',
		'aboutData.limits.pilot'
	];
</script>

<svelte:head>
	<title>{t('aboutData.title')} | {t('app.name')}</title>
	<meta name="description" content={t('aboutData.lead')} />
</svelte:head>

<article class="mx-auto flex max-w-3xl flex-col gap-12 px-5 pt-10 pb-20 lg:pt-16">
	<header class="flex flex-col gap-3">
		<h1 class="text-heading">{t('aboutData.title')}</h1>
		<p class="text-lead text-ink-muted">{t('aboutData.lead')}</p>
	</header>

	<InfoSection id="sumber" icon="map" title={t('aboutData.sources.title')}>
		<ul class="grid gap-3 sm:grid-cols-2">
			{#each SOURCES as source (source)}
				<li class="flex flex-col gap-1.5 rounded-card bg-surface p-4 shadow-card">
					<h3 class="font-bold">{t(`aboutData.sources.${source}.name`)}</h3>
					<p>{t(`aboutData.sources.${source}.use`)}</p>
					<p class="text-sm text-ink-muted">{t(`aboutData.sources.${source}.license`)}</p>
				</li>
			{/each}
		</ul>
	</InfoSection>

	<InfoSection id="cara-hitung" icon="sliders" title={t('aboutData.method.title')}>
		<ol class="flex flex-col gap-3">
			{#each STEPS as step, index (step)}
				<li class="flex gap-4 rounded-card bg-surface p-4 shadow-card">
					<span
						aria-hidden="true"
						class="flex size-8 flex-none items-center justify-center rounded-full bg-brand font-bold text-on-brand"
					>
						{index + 1}
					</span>
					<div class="flex flex-col gap-1">
						<h3 class="font-bold">{t(`aboutData.method.${step}.title`)}</h3>
						<p class="text-ink-muted">{t(`aboutData.method.${step}.body`)}</p>
					</div>
				</li>
			{/each}
		</ol>
		<p class="rounded-card bg-brand-soft p-4 font-bold text-brand">{t('aboutData.method.scale')}</p>
	</InfoSection>

	<InfoSection id="batasan" icon="shield" title={t('aboutData.limits.title')}>
		<ul class="flex list-disc flex-col gap-2 pl-6">
			{#each LIMITS as limit (limit)}
				<li>{t(limit)}</li>
			{/each}
		</ul>
		<p class="text-ink-muted">{t('aboutData.version')}</p>
	</InfoSection>
</article>
