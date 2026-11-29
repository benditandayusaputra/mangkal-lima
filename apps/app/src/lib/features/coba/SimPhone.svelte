<script lang="ts">
	import { resolve } from '$app/paths';
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import ChatComposer from './ChatComposer.svelte';
	import ChatThread from './ChatThread.svelte';
	import PersonaPicker from './PersonaPicker.svelte';
	import SimToolbar from './SimToolbar.svelte';
	import { personaInfo } from './personas';
	import { useSimSession } from './sim-session.svelte';

	interface Props {
		readonly onlocation: () => void;
		readonly onvendor: () => void;
	}

	const { onlocation, onvendor }: Props = $props();
	const session = useSimSession();

	const subtitle = $derived(
		session.persona ? t('coba.as', { name: t(personaInfo(session.persona).name) }) : t('coba.title')
	);
</script>

<div class="relative">
	{#if session.status === 'idle'}
		<span
			aria-hidden="true"
			class="absolute -top-4 left-1/2 z-10 flex -translate-x-1/2 animate-bounce items-center gap-1.5 rounded-pill bg-accent px-3.5 py-1.5 text-sm font-extrabold text-on-accent shadow-raised motion-reduce:animate-none"
		>
			<Icon name="tap" size="sm" />{t('coba.startHere')}
		</span>
	{/if}
	<div
		class="flex h-[min(46rem,calc(100dvh-6rem))] min-h-[34rem] flex-col overflow-hidden rounded-[2rem] border-[6px] border-footer bg-surface shadow-raised ring-brand/25 transition-shadow {session.status ===
		'idle'
			? 'ring-8'
			: 'ring-4'}"
	>
		<header class="flex items-center gap-3 bg-brand px-4 py-3 text-on-brand">
			<img src="/logo-mark.png" alt="" width="36" height="36" class="rounded-xl bg-surface p-0.5" />
			<span class="flex min-w-0 flex-1 flex-col">
				<span class="font-bold">{t('app.name')}</span>
				<span class="truncate text-sm text-on-brand-muted">{subtitle}</span>
			</span>
			<span class="rounded-pill bg-accent px-2.5 py-0.5 text-xs font-extrabold text-on-accent">
				{t('coba.badge')}
			</span>
		</header>
		{#if session.status !== 'idle'}
			<SimToolbar {onvendor} />
		{/if}
		{#if session.status === 'idle'}
			<PersonaPicker />
		{:else if session.status === 'starting'}
			<div
				role="status"
				class="flex flex-1 flex-col items-center justify-center gap-4 bg-canvas p-6 font-semibold text-ink-muted"
			>
				<span
					aria-hidden="true"
					class="size-12 animate-spin rounded-full border-4 border-brand-soft border-t-brand"
				></span>
				{t('coba.starting')}
			</div>
		{:else if session.status === 'limited' || session.status === 'error'}
			<div
				role="alert"
				class="flex flex-1 flex-col items-center justify-center gap-3 bg-canvas p-6 text-center"
			>
				<span
					aria-hidden="true"
					class="flex size-12 items-center justify-center rounded-2xl bg-accent-soft text-accent-text"
				>
					<Icon name={session.status === 'limited' ? 'users' : 'wifiOff'} size="lg" />
				</span>
				<h2 class="text-lg font-bold">
					{session.status === 'limited' ? t('coba.limited.title') : t('errors.generic')}
				</h2>
				{#if session.status === 'limited'}
					<p class="text-[15px] leading-relaxed text-ink-muted">{t('coba.limited.body')}</p>
					<a href={resolve('/(public)/peta')} class="font-bold">{t('landing.ctaMap')}</a>
				{:else}
					<button
						type="button"
						onclick={() => {
							if (session.persona) void session.start(session.persona);
						}}
						class="flex min-h-11 items-center gap-2 rounded-xl bg-brand px-4 font-bold text-on-brand"
					>
						<Icon name="refresh" size="md" />{t('action.retry')}
					</button>
				{/if}
			</div>
		{:else}
			<ChatThread {onlocation} {onvendor} />
			<ChatComposer {onlocation} />
		{/if}
	</div>
</div>
