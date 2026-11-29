<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { t } from '#lib/i18n/messages.ts';
	import { PERSONAS } from './personas';
	import { useSimSession } from './sim-session.svelte';

	const session = useSimSession();
</script>

<div class="flex flex-1 flex-col gap-4 overflow-y-auto bg-canvas px-4 py-6">
	<div class="flex flex-col gap-1">
		<h2 class="text-xl font-bold">{t('coba.pick.title')}</h2>
		<p class="text-[15px] leading-relaxed text-ink-muted">{t('coba.pick.lead')}</p>
	</div>
	<ul class="flex flex-col gap-3">
		{#each PERSONAS as persona (persona.id)}
			<li>
				<button
					type="button"
					disabled={session.status === 'starting'}
					onclick={() => {
						void session.start(persona.id);
					}}
					class="group flex w-full items-center gap-3.5 rounded-2xl border-[1.5px] border-brand/30 bg-surface p-3 text-left shadow-card hover:border-brand hover:shadow-raised disabled:opacity-60"
				>
					<img src={persona.avatar} alt="" width="56" height="56" class="rounded-full" />
					<span class="flex flex-1 flex-col">
						<span class="text-lg font-bold">{t(persona.name)}</span>
						<span class="text-sm text-ink-muted">{t(persona.detail)}</span>
					</span>
					<span
						aria-hidden="true"
						class="flex size-9 flex-none items-center justify-center rounded-full bg-brand-soft text-brand group-hover:bg-brand group-hover:text-on-brand"
					>
						<Icon name="chevronRight" />
					</span>
				</button>
			</li>
		{/each}
	</ul>
</div>
