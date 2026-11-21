<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const card = 'flex flex-col overflow-hidden rounded-3xl bg-surface shadow-card';
	const visual = 'relative flex h-40 items-center justify-center';
	const number =
		'absolute top-3.5 left-4 flex size-8 items-center justify-center rounded-xl bg-surface font-extrabold text-brand';
	const chip = 'rounded-xl bg-surface px-3 py-1.5 text-xs font-bold shadow-card';
	const reports = [
		{ key: 'report.RAMAI', icon: 'up', tone: 'bg-success-soft text-success' },
		{ key: 'report.BIASA', icon: 'flat', tone: 'bg-info-soft text-info' },
		{ key: 'report.SEPI', icon: 'down', tone: 'bg-danger-soft text-danger' }
	] as const;
</script>

{#snippet step(title: string, body: string)}
	<div class="flex flex-col gap-1.5 px-5 pt-4.5 pb-5.5">
		<h3 class="text-xl font-extrabold tracking-tight">{title}</h3>
		<p class="leading-relaxed text-ink-muted">{body}</p>
	</div>
{/snippet}

<section class="mx-auto flex max-w-6xl flex-col gap-6 px-5 py-10">
	<div class="flex flex-col gap-1.5">
		<span class="text-sm font-extrabold tracking-widest text-brand uppercase">
			{t('landing.steps.eyebrow')}
		</span>
		<h2 class="text-[clamp(28px,4.5vw,40px)] font-extrabold tracking-tight">
			{t('landing.steps.title')}
		</h2>
	</div>
	<ol class="grid gap-4.5 md:grid-cols-3">
		<li class={card}>
			<div aria-hidden="true" class="{visual} bg-blush">
				<span class={number}>1</span>
				<div class="flex flex-col gap-1.5">
					<span class={chip}>{t('landing.step1.chipProduct')}</span>
					<span class={chip}>{t('landing.step1.chipHours')}</span>
				</div>
			</div>
			{@render step(t('landing.step1.title'), t('landing.step1.body'))}
		</li>
		<li class={card}>
			<div aria-hidden="true" class="{visual} bg-brand-soft">
				<span class={number}>2</span>
				<div
					class="flex w-52 flex-col gap-2 rounded-2xl bg-surface px-3 py-2.5 text-xs shadow-raised"
				>
					<span class="font-extrabold">{t('app.name')}</span>
					<span class="leading-normal">{t('landing.step2.message')}</span>
					<span class="flex gap-1.5 font-extrabold text-brand">
						<span class="flex-1 rounded-lg bg-brand-soft p-1 text-center">
							{t('landing.step2.listen')}
						</span>
						<span class="flex-1 rounded-lg bg-brand-soft p-1 text-center">
							{t('landing.step2.dayOff')}
						</span>
					</span>
				</div>
			</div>
			{@render step(t('landing.step2.title'), t('landing.step2.body'))}
		</li>
		<li class={card}>
			<div aria-hidden="true" class="{visual} bg-accent-soft">
				<span class={number}>3</span>
				<div class="flex flex-col gap-2">
					{#each reports as report (report.key)}
						<span
							class="flex items-center gap-2 rounded-xl bg-surface py-1.5 pr-3.5 pl-1.5 text-sm font-extrabold shadow-card"
						>
							<span class="flex size-7 items-center justify-center rounded-lg {report.tone}">
								<Icon name={report.icon} size="sm" />
							</span>
							{t(report.key)}
						</span>
					{/each}
				</div>
			</div>
			{@render step(t('landing.step3.title'), t('landing.step3.body'))}
		</li>
	</ol>
</section>
