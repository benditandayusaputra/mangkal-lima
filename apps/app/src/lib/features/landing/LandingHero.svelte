<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const perks = ['landing.perk.free', 'landing.perk.noTyping', 'landing.perk.offline'] as const;
	const cta =
		'flex min-h-14 items-center justify-center gap-2.5 rounded-button px-6 text-[17px] font-bold no-underline';
</script>

<section class="overflow-hidden bg-surface">
	<div
		class="mx-auto grid max-w-6xl items-center gap-10 px-5 pt-10 pb-16 md:grid-cols-2 md:pt-14 md:pb-20"
	>
		<div class="flex flex-col gap-6">
			<span
				class="inline-flex items-center gap-1.5 self-start rounded-pill bg-brand-soft py-1.5 pr-3.5 pl-2.5 text-sm font-semibold text-brand"
			>
				<Icon name="pin" size="sm" />{t('landing.badge')}
			</span>
			<h1 class="max-w-[16ch] text-display">
				{t('landing.titleStart')}
				<span class="text-brand-bright">{t('landing.titleHighlight')}</span>
				{t('landing.titleEnd')}
			</h1>
			<p class="max-w-[38ch] text-lead text-ink-muted">{t('landing.lead')}</p>
			<div class="flex flex-wrap gap-3 pt-1">
				<a
					href={resolve('/(public)/coba')}
					class="{cta} bg-brand text-on-brand shadow-raised hover:bg-brand-strong hover:text-on-brand"
				>
					<Icon name="chat" />{t('landing.ctaTry')}
				</a>
				<a
					href={resolve('/(public)/peta')}
					class="{cta} border-[1.5px] border-line bg-surface text-ink hover:border-brand hover:text-brand"
				>
					<Icon name="map" />{t('landing.ctaMap')}
				</a>
			</div>
			<ul class="flex flex-wrap gap-x-6 gap-y-2">
				{#each perks as perk (perk)}
					<li class="flex items-center gap-2 text-[15px] font-medium text-ink-muted">
						<Icon name="check" size="sm" class="text-brand-bright" />{t(perk)}
					</li>
				{/each}
			</ul>
		</div>
		<img
			src="/ilustrasi/hero.svg"
			alt=""
			width="600"
			height="520"
			fetchpriority="high"
			class="mx-auto h-auto w-full max-w-xl"
		/>
	</div>
</section>
