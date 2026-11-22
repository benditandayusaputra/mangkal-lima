<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const cta =
		'flex min-h-14 items-center justify-center gap-2.5 rounded-button px-5 text-[17px] font-bold no-underline';
</script>

<section class="mx-auto max-w-6xl px-5 py-14">
	<div
		class="grid items-center gap-6 overflow-hidden rounded-[32px] bg-brand px-6 pt-8 text-on-brand md:grid-cols-[6fr_5fr] md:px-10 md:pt-0"
	>
		<div class="flex flex-col gap-4 md:py-12">
			<h2 class="text-[clamp(28px,4vw,40px)] leading-tight font-extrabold tracking-tight">
				{t('landing.closing.title')}
			</h2>
			<p class="max-w-[40ch] text-lg leading-relaxed text-on-brand-muted">
				{t('landing.closing.body')}
			</p>
			<div class="flex flex-wrap gap-3 pt-1">
				<a
					href={resolve('/(public)/coba')}
					class="{cta} bg-accent text-ink hover:bg-surface hover:text-ink"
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
