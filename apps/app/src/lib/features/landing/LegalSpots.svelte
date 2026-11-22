<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const never = [
		{ key: 'landing.legal.never1', icon: 'footpath' },
		{ key: 'landing.legal.never2', icon: 'road' },
		{ key: 'landing.legal.never3', icon: 'busStop' },
		{ key: 'landing.legal.never4', icon: 'bridge' },
		{ key: 'landing.legal.never5', icon: 'whistle' }
	] as const;
	const allowed = [
		{ key: 'landing.legal.allowed1', icon: 'houses' },
		{ key: 'landing.legal.allowed2', icon: 'store' },
		{ key: 'landing.legal.allowed3', icon: 'tent' },
		{ key: 'landing.legal.allowed4', icon: 'key' }
	] as const;
	const item = 'flex items-center gap-3 text-lg font-semibold';
	const badge = 'flex size-11 flex-none items-center justify-center rounded-xl';
</script>

<section class="mx-auto flex max-w-6xl flex-col gap-7 px-5 py-14">
	<div class="flex items-center gap-3.5">
		<span
			aria-hidden="true"
			class="flex size-13 items-center justify-center rounded-2xl bg-brand-soft text-brand"
		>
			<Icon name="shield" size="lg" />
		</span>
		<h2 class="text-[clamp(26px,4.5vw,38px)] leading-tight font-extrabold tracking-tight">
			{t('landing.legal.title')}
		</h2>
	</div>
	<img
		src="/ilustrasi/titik.svg"
		alt=""
		width="960"
		height="250"
		loading="lazy"
		decoding="async"
		class="h-auto w-full rounded-3xl bg-surface p-4 shadow-card"
	/>
	<div class="grid gap-4.5 md:grid-cols-2">
		<div class="flex flex-col gap-3.5 rounded-3xl bg-surface p-5 shadow-card">
			<h3 class="text-base font-extrabold text-danger">{t('landing.legal.never')}</h3>
			<ul class="flex flex-col gap-3">
				{#each never as spot (spot.key)}
					<li class={item}>
						<span aria-hidden="true" class="{badge} bg-danger-soft text-danger">
							<Icon name={spot.icon} />
						</span>
						{t(spot.key)}
					</li>
				{/each}
			</ul>
		</div>
		<div class="flex flex-col gap-3.5 rounded-3xl bg-surface p-5 shadow-card">
			<h3 class="text-base font-extrabold text-success">{t('landing.legal.allowed')}</h3>
			<ul class="flex flex-col gap-3">
				{#each allowed as spot (spot.key)}
					<li class={item}>
						<span aria-hidden="true" class="{badge} bg-success-soft text-success">
							<Icon name={spot.icon} />
						</span>
						{t(spot.key)}
					</li>
				{/each}
			</ul>
		</div>
	</div>
</section>
