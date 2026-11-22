<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const perks = [
		{ key: 'landing.perk.free', icon: 'gift' },
		{ key: 'landing.perk.noTyping', icon: 'tap' },
		{ key: 'landing.perk.offline', icon: 'wifiOff' }
	] as const;
	const cta =
		'flex min-h-14 w-full items-center justify-center gap-2.5 rounded-button px-6 text-[17px] font-bold no-underline sm:w-auto';
</script>

<section class="relative isolate overflow-hidden bg-surface">
	<div
		aria-hidden="true"
		class="absolute inset-0 -z-10 bg-[url('/ilustrasi/corak.svg')] [mask-image:radial-gradient(ellipse_90%_45%_at_50%_0%,black_15%,transparent_75%)] bg-size-[180px] opacity-70"
	></div>
	<div
		class="mx-auto grid max-w-6xl items-center gap-10 px-5 pt-8 pb-14 lg:grid-cols-2 lg:pt-14 lg:pb-20"
	>
		<div class="flex flex-col gap-6">
			<span
				class="inline-flex items-center gap-1.5 self-start rounded-pill bg-brand-soft py-1.5 pr-3.5 pl-2.5 text-sm font-semibold text-brand"
			>
				<Icon name="pin" size="sm" />{t('landing.badge')}
			</span>
			<h1 class="text-display">
				<span class="block">{t('landing.titleStart')}</span>
				<span class="block">
					<span class="text-brand-bright">{t('landing.titleHighlight')}</span>
					{t('landing.titleMid')}
				</span>
				<span class="block">{t('landing.titleEnd')}</span>
			</h1>
			<p class="max-w-[38ch] text-lead text-ink-muted">{t('landing.lead')}</p>
			<div class="flex flex-col gap-3 pt-1 sm:flex-row">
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
			<ul class="flex flex-col gap-3">
				{#each perks as perk (perk.key)}
					<li class="flex items-center gap-2.5 text-base font-semibold text-ink">
						<span
							aria-hidden="true"
							class="flex size-8 flex-none items-center justify-center rounded-lg bg-brand-soft text-brand"
						>
							<Icon name={perk.icon} size="md" />
						</span>
						{t(perk.key)}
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
