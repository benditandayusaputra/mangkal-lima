<script lang="ts">
	import { viewer } from '#lib/auth/viewer.svelte.ts';
	import PetaView from '#lib/features/peta/PetaView.svelte';
	import { t } from '#lib/i18n/messages.ts';
</script>

<svelte:head>
	<title>{t('map.title')} | {t('app.name')}</title>
</svelte:head>

<PetaView locked={viewer.status !== 'signedIn'} prompt={viewer.status === 'signedOut'} />
