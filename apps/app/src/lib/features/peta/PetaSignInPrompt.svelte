<script lang="ts">
	import { resolve } from '$app/paths';
	import { RETURN_QUERY } from '#lib/auth/return-to.ts';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const button =
		'flex min-h-12 items-center justify-center gap-2 rounded-button px-5 font-bold no-underline';
</script>

<section
	aria-labelledby="peta-terkunci"
	class="flex max-w-md flex-col items-center gap-3 rounded-sheet bg-surface p-6 text-center shadow-raised"
>
	<span
		aria-hidden="true"
		class="flex size-12 items-center justify-center rounded-2xl bg-brand-soft text-brand"
	>
		<Icon name="lock" size="lg" />
	</span>
	<h2 id="peta-terkunci" class="text-title">{t('map.locked.title')}</h2>
	<p class="text-ink-muted">{t('map.locked.body')}</p>
	<div class="flex w-full flex-col gap-2.5 sm:flex-row">
		<a
			href="{resolve('/(public)/masuk')}?{RETURN_QUERY.peta}"
			class="{button} flex-1 bg-brand text-on-brand shadow-raised hover:bg-brand-strong hover:text-on-brand"
		>
			<Icon name="fingerprint" />{t('nav.signIn')}
		</a>
		<a
			href={resolve('/(public)/daftar')}
			class="{button} flex-1 border-[1.5px] border-line text-ink hover:border-brand hover:text-brand"
		>
			<Icon name="userPlus" />{t('map.locked.register')}
		</a>
	</div>
</section>
