<script lang="ts">
	import Icon from '#lib/components/Icon.svelte';
	import { jakartaClock } from '#lib/features/pedagang/format.ts';
	import { t } from '#lib/i18n/messages.ts';
	import DetailCard from './DetailCard.svelte';
	import type { LoginLink } from './companion-api';
	import type { ActionState } from './vendor-detail.svelte';

	interface Props {
		readonly name: string;
		readonly link: LoginLink | undefined;
		readonly status: ActionState;
		readonly onsend: () => Promise<void>;
	}

	const { name, link, status, onsend }: Props = $props();

	let showQr = $state(false);
	let copied = $state(false);
	const qrSource = $derived(
		link ? `data:image/svg+xml;charset=utf-8,${encodeURIComponent(link.qrSvg)}` : undefined
	);

	async function send(withQr: boolean): Promise<void> {
		showQr = withQr;
		copied = false;
		await onsend();
	}

	async function copy(): Promise<void> {
		if (link === undefined) return;
		await navigator.clipboard.writeText(link.url);
		copied = true;
	}

	const button =
		'flex min-h-13 flex-1 items-center justify-center gap-2 rounded-button px-4 font-bold';
</script>

<DetailCard id="tautan-masuk" icon="link" title={t('companion.link.title', { name })}>
	<p class="text-ink-muted">{t('companion.link.hint')}</p>
	<div class="flex flex-col gap-3 sm:flex-row">
		<button
			type="button"
			class="{button} bg-brand text-on-brand"
			disabled={status === 'busy'}
			onclick={() => void send(false)}
		>
			<Icon name="send" />
			{t('companion.link.send')}
		</button>
		<button
			type="button"
			class="{button} border-[1.5px] border-line bg-surface text-ink"
			disabled={status === 'busy'}
			onclick={() => void send(true)}
		>
			<Icon name="qr" />
			{t('companion.link.qr')}
		</button>
	</div>
	<div aria-live="polite" class="flex flex-col gap-3">
		{#if status === 'failed'}
			<p class="font-bold text-danger">{t('errors.generic')}</p>
		{:else if status === 'done' && link}
			<p class="font-bold {link.sentToWhatsapp ? 'text-success' : ''}">
				{link.sentToWhatsapp ? t('companion.link.sent') : t('companion.link.notSent')}
				{t('companion.link.expires', { time: jakartaClock(Date.parse(link.expiresAt)) })}
			</p>
		{/if}
	</div>
	{#if status === 'done' && link && (showQr || !link.sentToWhatsapp)}
		<img
			src={qrSource}
			alt={t('companion.link.qrAlt', { name })}
			width="200"
			height="200"
			class="self-center rounded-xl bg-white p-3"
		/>
		<button
			type="button"
			class="flex min-h-11 items-center justify-center gap-2 self-center font-bold text-brand"
			onclick={() => void copy()}
		>
			<Icon name="clipboard" size="md" />
			{copied ? t('companion.link.copied') : t('companion.link.copy')}
		</button>
	{/if}
</DetailCard>
