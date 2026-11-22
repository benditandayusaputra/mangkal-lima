<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const points = [
		{ icon: 'down', title: 'landing.problem.point1.title', body: 'landing.problem.point1.body' },
		{ icon: 'whistle', title: 'landing.problem.point2.title', body: 'landing.problem.point2.body' },
		{ icon: 'clock', title: 'landing.problem.point3.title', body: 'landing.problem.point3.body' }
	] as const;
</script>

<section class="mx-auto grid max-w-6xl items-center gap-8 px-5 py-14 md:grid-cols-[5fr_6fr]">
	<img
		src="/ilustrasi/masalah.svg"
		alt=""
		width="540"
		height="390"
		loading="lazy"
		decoding="async"
		class="mx-auto h-auto w-full max-w-md"
	/>
	<div class="flex flex-col gap-5">
		<span class="text-sm font-extrabold tracking-widest text-danger uppercase">
			{t('landing.problem.eyebrow')}
		</span>
		<h2 class="text-[clamp(26px,3.6vw,36px)] leading-tight font-extrabold tracking-tight">
			{t('landing.problem.text')}
		</h2>
		<ul class="flex flex-col gap-3">
			{#each points as point (point.title)}
				<li class="flex gap-3.5 rounded-card bg-surface p-4 shadow-card">
					<span
						aria-hidden="true"
						class="flex size-11 flex-none items-center justify-center rounded-xl bg-danger-soft text-danger"
					>
						<Icon name={point.icon} size="lg" />
					</span>
					<span class="flex flex-col gap-0.5">
						<span class="text-lg font-extrabold">{t(point.title)}</span>
						<span class="leading-snug text-ink-muted">{t(point.body)}</span>
					</span>
				</li>
			{/each}
		</ul>
	</div>
</section>
