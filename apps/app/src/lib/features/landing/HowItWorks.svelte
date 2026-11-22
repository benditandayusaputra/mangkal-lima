<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';

	const steps = [
		{ art: 'keluarga', tone: 'bg-blush', title: 'landing.step1.title', body: 'landing.step1.body' },
		{
			art: 'pagi',
			tone: 'bg-brand-soft',
			title: 'landing.step2.title',
			body: 'landing.step2.body'
		},
		{
			art: 'lapor',
			tone: 'bg-accent-soft',
			title: 'landing.step3.title',
			body: 'landing.step3.body'
		}
	] as const;
</script>

<section class="bg-surface">
	<div class="mx-auto flex max-w-6xl flex-col gap-7 px-5 py-14">
		<div class="flex flex-col gap-1.5">
			<span class="text-sm font-extrabold tracking-widest text-brand uppercase">
				{t('landing.steps.eyebrow')}
			</span>
			<h2 class="text-[clamp(28px,4.5vw,40px)] font-extrabold tracking-tight">
				{t('landing.steps.title')}
			</h2>
		</div>
		<ol class="grid gap-5 md:grid-cols-3">
			{#each steps as step, index (step.art)}
				<li class="flex flex-col overflow-hidden rounded-3xl bg-surface shadow-card">
					<div class="relative px-4 pt-12 {step.tone}">
						<span
							aria-hidden="true"
							class="absolute top-3.5 left-4 flex size-9 items-center justify-center rounded-xl bg-surface text-lg font-extrabold text-brand shadow-card"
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
					<div class="flex flex-col gap-1.5 px-5 pt-4.5 pb-5.5">
						<h3 class="text-xl font-extrabold tracking-tight">{t(step.title)}</h3>
						<p class="leading-relaxed text-ink-muted">{t(step.body)}</p>
					</div>
				</li>
			{/each}
		</ol>
	</div>
</section>
