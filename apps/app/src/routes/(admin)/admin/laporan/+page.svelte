<script lang="ts">
	import { onMount } from 'svelte';
	import Icon from '#lib/components/Icon.svelte';
	import AdminHeading from '#lib/features/admin/AdminHeading.svelte';
	import LoadBlock from '#lib/features/admin/LoadBlock.svelte';
	import Pager from '#lib/features/admin/Pager.svelte';
	import { decideModeration, listModeration } from '#lib/features/admin/admin-api.ts';
	import { dateTime } from '#lib/features/admin/format.ts';
	import { PagedList } from '#lib/features/admin/paged.svelte.ts';
	import { mapsUrl } from '#lib/features/coba/chat.ts';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	const list = new PagedList(listModeration);
	let busyId = $state<string>();
	let outcome = $state<MessageKey>();

	onMount(() => {
		void list.refresh();
	});

	async function decide(id: string, approve: boolean): Promise<void> {
		busyId = id;
		try {
			await decideModeration(id, approve);
			outcome = approve ? 'admin.moderation.approved' : 'admin.moderation.rejected';
			await list.refresh();
		} catch {
			outcome = 'errors.generic';
		} finally {
			busyId = undefined;
		}
	}

	const button =
		'flex min-h-11 items-center gap-2 rounded-button border-[1.5px] px-4 text-sm font-bold';
</script>

<svelte:head>
	<title>{t('admin.moderation.title')} | {t('app.name')}</title>
</svelte:head>

<AdminHeading title={t('admin.moderation.title')} lead={t('admin.moderation.lead')} />

<div aria-live="polite">
	{#if outcome}
		<p class="font-bold {outcome === 'errors.generic' ? 'text-danger' : 'text-success'}">
			{t(outcome)}
		</p>
	{/if}
</div>

<LoadBlock
	load={list.load}
	empty={list.items.length === 0}
	emptyText={t('admin.moderation.empty')}
	boxed
	onretry={() => void list.refresh()}
>
	<ul class="flex flex-col gap-3">
		{#each list.items as item (item.id)}
			<li class="flex flex-col gap-3 rounded-card bg-surface p-5 shadow-card">
				<div class="flex flex-wrap items-center gap-2 text-sm">
					<span
						class="flex items-center gap-1.5 rounded-pill bg-danger-soft px-2.5 py-1 font-bold text-danger"
					>
						<Icon name="shield" size="sm" />
						{t(`admin.moderation.${item.kind}`)}
					</span>
					<span class="text-ink-muted tabular-nums">{dateTime(item.createdAt)}</span>
				</div>
				<p class="font-bold">{item.summary}</p>
				<div class="flex flex-wrap gap-2">
					<button
						type="button"
						class="{button} border-brand bg-brand text-on-brand"
						disabled={busyId === item.id}
						onclick={() => void decide(item.id, true)}
					>
						<Icon name="check" size="md" />
						{t('admin.moderation.approve')}
					</button>
					<button
						type="button"
						class="{button} border-line text-danger"
						disabled={busyId === item.id}
						onclick={() => void decide(item.id, false)}
					>
						<Icon name="close" size="md" />
						{t('admin.moderation.reject')}
					</button>
					{#if item.location}
						<a
							href={mapsUrl(item.location.lat, item.location.lng)}
							rel="external noopener"
							target="_blank"
							class="{button} border-line text-ink no-underline"
						>
							<Icon name="map" size="md" />
							{t('admin.moderation.openMap')}
						</a>
					{/if}
				</div>
			</li>
		{/each}
	</ul>
</LoadBlock>
<Pager {list} />
