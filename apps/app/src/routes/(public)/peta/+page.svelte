<script lang="ts">
	import { viewer } from '#lib/auth/viewer.svelte.ts';
	import PetaLocked from '#lib/features/peta/PetaLocked.svelte';
	import PetaView from '#lib/features/peta/PetaView.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('map.title')} | {t('app.name')}</title>
</svelte:head>

{#if viewer.status === 'signedIn'}
	<PetaView />
{:else}
	<PetaLocked checking={viewer.status === 'checking'} />
{/if}
