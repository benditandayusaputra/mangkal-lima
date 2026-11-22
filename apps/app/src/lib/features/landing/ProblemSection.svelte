<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';
	import SectionHeading from './SectionHeading.svelte';

	const STAGGER_MS = 90;
	const points = [
		{ icon: 'down', title: 'landing.problem.point1.title', body: 'landing.problem.point1.body' },
		{ icon: 'clock', title: 'landing.problem.point2.title', body: 'landing.problem.point2.body' },
		{ icon: 'navigate', title: 'landing.problem.point3.title', body: 'landing.problem.point3.body' }
	] as const;
</script>

<section
	class="mx-auto grid max-w-6xl items-center gap-10 px-5 py-16 md:grid-cols-[5fr_6fr] md:py-24"
>
	<img
		use:reveal
		src="/ilustrasi/masalah.svg"
		alt=""
		width="540"
		height="400"
		loading="lazy"
		decoding="async"
		class="mx-auto h-auto w-full max-w-md dark:rounded-[2.5rem] dark:bg-art-mint dark:p-5"
	/>
	<div class="flex flex-col gap-8">
		<SectionHeading title={t('landing.problem.title')} lead={t('landing.problem.lead')} />
		<ul class="flex flex-col gap-3">
			{#each points as point, index (point.title)}
				<li
					use:reveal={index * STAGGER_MS}
					class="flex flex-col gap-2 rounded-card bg-surface p-4.5 shadow-card"
				>
					<span class="flex items-center gap-3">
						<span
							aria-hidden="true"
							class="flex size-10 flex-none items-center justify-center rounded-xl bg-danger-soft text-danger"
						>
							<Icon name={point.icon} />
						</span>
						<span class="text-lg leading-snug font-bold text-balance">{t(point.title)}</span>
					</span>
					<span class="leading-relaxed text-pretty text-ink-muted">{t(point.body)}</span>
				</li>
			{/each}
		</ul>
	</div>
</section>
