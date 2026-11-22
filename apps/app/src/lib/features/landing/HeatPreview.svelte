<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	const STAGGER_MS = 90;
	const features = [
		{ icon: 'store', key: 'landing.heat.product' },
		{ icon: 'clock', key: 'landing.heat.hour' },
		{ icon: 'calendar', key: 'landing.heat.day' },
		{ icon: 'sparkle', key: 'landing.heat.reason' }
	] as const;
</script>

<section
	class="mx-auto grid max-w-6xl items-center gap-10 px-5 py-16 md:py-24 lg:grid-cols-[6fr_5fr]"
>
	<div class="flex flex-col gap-8">
		<SectionHeading title={t('landing.heat.title')} lead={t('landing.heat.lead')} />
		<ul class="grid gap-3 sm:grid-cols-2">
			{#each features as feature, index (feature.key)}
				<li
					use:reveal={index * STAGGER_MS}
					class="flex items-center gap-3 rounded-card bg-surface p-4 text-base leading-snug font-semibold shadow-card"
				>
					<span
						aria-hidden="true"
						class="flex size-10 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
					>
						<Icon name={feature.icon} />
					</span>
					<span class="text-balance">{t(feature.key)}</span>
				</li>
			{/each}
		</ul>
		<a
			use:reveal
			href={resolve('/(public)/peta')}
			class="flex min-h-14 w-full items-center justify-center gap-2.5 self-start rounded-button bg-brand px-6 text-[17px] font-bold text-on-brand no-underline shadow-raised hover:bg-brand-strong hover:text-on-brand sm:w-auto"
		>
			<Icon name="map" />{t('landing.heat.cta')}
		</a>
	</div>
	<img
		use:reveal
		src="/ilustrasi/peta.svg"
		alt=""
		width="520"
		height="420"
		loading="lazy"
		decoding="async"
		class="mx-auto h-auto w-full max-w-lg"
	/>
</section>
