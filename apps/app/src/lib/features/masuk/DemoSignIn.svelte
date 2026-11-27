<script lang="ts">
	import { onMount } from 'svelte';
	import {
		fetchDemoAccounts,
		signInAsDemo,
		type DemoAccount,
		type SessionUser
	} from '#lib/auth/auth-api.ts';
	import Icon from '#lib/components/Icon.svelte';
	import type { IconName } from '#lib/components/icons.ts';
	import { t } from '#lib/i18n/messages.ts';

	interface Props {
		readonly onsignedin: (user: SessionUser) => void;
	}

	const { onsignedin }: Props = $props();

	const ICONS: Readonly<Record<DemoAccount, IconName>> = {
		VENDOR: 'store',
		COMPANION: 'users',
		ADMIN: 'shield'
	};

	let accounts = $state<readonly DemoAccount[]>([]);
	let busy = $state<DemoAccount>();
	let failed = $state(false);

	onMount(() => {
		fetchDemoAccounts()
			.then((found) => (accounts = found))
			.catch(() => (accounts = []));
	});

	async function signIn(account: DemoAccount): Promise<void> {
		busy = account;
		failed = false;
		try {
			onsignedin(await signInAsDemo(account));
		} catch {
			failed = true;
			busy = undefined;
		}
	}
</script>

{#if accounts.length > 0}
	<section
		aria-labelledby="akun-demo"
		class="flex flex-col gap-3 rounded-card border-[1.5px] border-brand/30 bg-brand-soft p-4"
	>
		<div class="flex flex-col gap-1">
			<h2 id="akun-demo" class="text-title">{t('auth.demo.title')}</h2>
			<p class="text-sm text-ink-muted">{t('auth.demo.lead')}</p>
		</div>
		<ul class="flex flex-col gap-2">
			{#each accounts as account (account)}
				<li>
					<button
						type="button"
						disabled={busy !== undefined}
						aria-busy={busy === account}
						class="flex min-h-15 w-full items-center gap-3 rounded-button bg-surface px-4 py-2.5 text-left shadow-card disabled:opacity-60"
						onclick={() => void signIn(account)}
					>
						<span
							aria-hidden="true"
							class="flex size-10 flex-none items-center justify-center rounded-xl bg-brand-soft text-brand"
						>
							<Icon name={ICONS[account]} />
						</span>
						<span class="flex flex-1 flex-col">
							<span class="font-bold">{t(`auth.demo.${account}`)}</span>
							<span class="text-sm text-ink-muted">
								{busy === account ? t('auth.demo.busy') : t(`auth.demo.${account}.hint`)}
							</span>
						</span>
						<Icon name="chevronRight" size="md" class="text-ink-muted" />
					</button>
				</li>
			{/each}
		</ul>
		{#if failed}
			<p role="alert" class="font-bold text-danger">{t('auth.demo.failed')}</p>
		{/if}
	</section>
{/if}
