<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { reveal } from '#lib/util/reveal.ts';

	const cta =
		'flex min-h-14 w-full items-center justify-center gap-2.5 rounded-button px-6 text-[17px] font-bold no-underline sm:w-auto';
</script>

<section class="mx-auto max-w-6xl px-5 py-16 md:py-24">
	<div
		use:reveal
		class="grid items-center gap-6 overflow-hidden rounded-[32px] bg-brand px-6 pt-10 text-on-brand md:px-12 lg:grid-cols-[6fr_5fr] lg:pt-0"
	>
		<div class="flex flex-col gap-4 lg:py-14">
			<h2 class="max-w-[16ch] text-heading">{t('landing.closing.title')}</h2>
			<p class="max-w-[40ch] text-lead text-on-brand-muted">{t('landing.closing.body')}</p>
			<div class="flex flex-col gap-3 pt-2 sm:flex-row">
				<a
					href={resolve('/(public)/coba')}
					class="{cta} bg-accent text-on-accent hover:bg-surface hover:text-ink"
				>
					<Icon name="chat" />{t('landing.ctaTry')}
				</a>
				<a
					href={resolve('/(public)/peta')}
					class="{cta} border-[1.5px] border-on-brand-muted text-on-brand hover:bg-brand-strong hover:text-on-brand"
				>
					<Icon name="map" />{t('landing.ctaMap')}
				</a>
			</div>
		</div>
		<img
			src="/ilustrasi/penutup.svg"
			alt=""
			width="440"
			height="340"
			loading="lazy"
			decoding="async"
			class="mx-auto h-auto w-full max-w-sm self-end"
		/>
	</div>
</section>
