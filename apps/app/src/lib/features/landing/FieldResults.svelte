<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';

	const stats = [
		{ label: 'landing.results.hitRate', note: 'landing.results.hitRateNote' },
		{ label: 'landing.results.elderly', note: 'landing.results.elderlyNote' },
		{ label: 'landing.results.replied', note: 'landing.results.repliedNote' },
		{ label: 'landing.results.pilots', note: 'landing.results.pilotsNote' }
	] as const;
</script>

<section class="mx-auto flex max-w-6xl flex-col gap-4 px-5 pt-12 pb-12">
	<div class="flex flex-col gap-1.5">
		<h2 class="text-sm font-extrabold tracking-widest text-brand uppercase">
			{t('landing.results.eyebrow')}
		</h2>
		<p class="text-ink-muted">{t('landing.results.note')}</p>
	</div>
	<dl class="grid grid-cols-2 gap-3 md:grid-cols-4">
		{#each stats as stat (stat.label)}
			<div class="flex flex-col gap-1 rounded-[20px] bg-surface p-4.5 shadow-card">
				<dt class="order-2 font-bold">{t(stat.label)}</dt>
				<dd class="order-1 text-2xl font-extrabold tracking-tight text-brand">
					{t('landing.results.pending')}
				</dd>
				<dd class="order-3 text-sm text-ink-muted">{t(stat.note)}</dd>
			</div>
		{/each}
	</dl>
</section>
