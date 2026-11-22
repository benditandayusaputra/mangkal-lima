<script lang="ts">
	import type { Passkey } from '#lib/auth/auth-api.ts';
	import Icon from '#lib/components/Icon.svelte';
	import TextField from '#lib/components/form/TextField.svelte';
	import { fullDate } from '#lib/features/pedagang/format.ts';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly passkey: Passkey;
		readonly busy: boolean;
		readonly onrename: (label: string) => Promise<boolean>;
		readonly onremove: () => Promise<boolean>;
	}

	const { passkey, busy, onrename, onremove }: Props = $props();
	const LABEL_MAX = 40;

	type Mode = 'view' | 'rename' | 'remove';
	let mode = $state<Mode>('view');
	let label = $state('');

	function startRename(): void {
		label = passkey.label;
		mode = 'rename';
	}

	async function save(event: SubmitEvent): Promise<void> {
		event.preventDefault();
		if (await onrename(label.trim())) mode = 'view';
	}

	const small =
		'flex min-h-11 items-center justify-center gap-2 rounded-button border-[1.5px] border-line px-4 font-bold';
</script>

<li class="flex flex-col gap-3 rounded-card border-[1.5px] border-line-soft p-4">
	{#if mode === 'rename'}
		<form class="flex flex-col gap-3" onsubmit={save}>
			<TextField
				id="label-{passkey.id}"
				label={t('account.passkeys.label')}
				maxlength={LABEL_MAX}
				required
				bind:value={label}
			/>
			<div class="flex gap-2">
				<button type="submit" class="{small} border-brand bg-brand text-on-brand" disabled={busy}>
					{t('account.passkeys.save')}
				</button>
				<button type="button" class={small} onclick={() => (mode = 'view')}>
					{t('account.passkeys.cancel')}
				</button>
			</div>
		</form>
	{:else}
		<div class="flex items-start gap-3">
			<span
				aria-hidden="true"
				class="flex size-11 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
			>
				<Icon name="fingerprint" />
			</span>
			<div class="flex flex-col gap-0.5">
				<p class="font-bold">{passkey.label}</p>
				<p class="text-sm text-ink-muted">
					{t('account.passkeys.created', { date: fullDate(passkey.createdAt) })}
				</p>
				{#if passkey.lastUsedAt}
					<p class="text-sm text-ink-muted">
						{t('account.passkeys.lastUsed', { date: fullDate(passkey.lastUsedAt) })}
					</p>
				{/if}
			</div>
		</div>
		{#if mode === 'remove'}
			<p class="font-bold">{t('account.passkeys.removeConfirm', { label: passkey.label })}</p>
		{/if}
		<div class="flex flex-wrap gap-2">
			{#if mode === 'remove'}
				<button
					type="button"
					class="{small} border-danger bg-danger text-on-brand"
					disabled={busy}
					onclick={() => void onremove()}
				>
					{t('account.passkeys.removeYes')}
				</button>
				<button type="button" class={small} onclick={() => (mode = 'view')}>
					{t('account.passkeys.cancel')}
				</button>
			{:else}
				<button type="button" class={small} onclick={startRename}>
					{t('account.passkeys.rename')}
				</button>
				<button type="button" class="{small} text-danger" onclick={() => (mode = 'remove')}>
					<Icon name="trash" size="md" />
					{t('account.passkeys.remove')}
				</button>
			{/if}
		</div>
	{/if}
</li>
