<script lang="ts">
	import { t } from '#lib/i18n/messages.ts';

	const swatches = ['bg-heat-1', 'bg-heat-2', 'bg-heat-3', 'bg-heat-4', 'bg-heat-5', 'bg-heat-6'];
</script>

<div class="flex w-40 flex-col gap-1.5 rounded-xl bg-surface p-2.5 shadow-card">
	<span class="text-xs font-bold">{t('map.legend.title')}</span>
	<span aria-hidden="true" class="flex overflow-hidden rounded">
		{#each swatches as swatch (swatch)}
			<span class="h-2 flex-1 {swatch}"></span>
		{/each}
	</span>
	<span class="flex justify-between text-xs text-ink-muted">
		<span>{t('map.legend.low')}</span><span>{t('map.legend.high')}</span>
	</span>
</div>
