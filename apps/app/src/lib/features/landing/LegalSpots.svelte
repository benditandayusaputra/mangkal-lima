<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';

	const never = [
		'landing.legal.never1',
		'landing.legal.never2',
		'landing.legal.never3',
		'landing.legal.never4',
		'landing.legal.never5'
	] as const;
	const allowed = [
		'landing.legal.allowed1',
		'landing.legal.allowed2',
		'landing.legal.allowed3',
		'landing.legal.allowed4'
	] as const;
	const item = 'flex items-center gap-3 font-semibold';
	const badge = 'flex size-10 flex-none items-center justify-center rounded-xl';
</script>

<section class="bg-surface">
	<div class="mx-auto flex max-w-6xl flex-col gap-6 px-5 py-11">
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
		<div class="grid gap-4.5 md:grid-cols-2">
			<div class="flex flex-col gap-3.5 rounded-[22px] bg-danger-tint p-5">
				<h3 class="text-sm font-extrabold text-danger">{t('landing.legal.never')}</h3>
				<ul class="flex flex-col gap-3">
					{#each never as key (key)}
						<li class={item}>
							<span aria-hidden="true" class="{badge} bg-danger-soft text-danger">
								<Icon name="ban" />
							</span>
							{t(key)}
						</li>
					{/each}
				</ul>
			</div>
			<div class="flex flex-col gap-3.5 rounded-[22px] bg-success-tint p-5">
				<h3 class="text-sm font-extrabold text-success">{t('landing.legal.allowed')}</h3>
				<ul class="flex flex-col gap-3">
					{#each allowed as key (key)}
						<li class={item}>
							<span aria-hidden="true" class="{badge} bg-success-soft text-success">
								<Icon name="check" />
							</span>
							{t(key)}
						</li>
					{/each}
				</ul>
			</div>
		</div>
	</div>
</section>
