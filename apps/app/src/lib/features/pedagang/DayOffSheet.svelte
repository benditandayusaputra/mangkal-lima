<script lang="ts">
	import BigChoice from '#lib/components/lansia/BigChoice.svelte';
	import Icon from '#lib/components/Icon.svelte';
	import { t, type MessageKey } from '#lib/i18n/messages.ts';

	interface Props {
		readonly available: boolean;
		readonly ondayoff: () => Promise<void>;
		readonly onsoldout: () => Promise<void>;
	}

	const { available, ondayoff, onsoldout }: Props = $props();

	type Mode = 'dayOff' | 'soldOut';
	type Step = 'choose' | 'confirm' | 'done' | 'failed';

	const COPY: Readonly<Record<Mode, Readonly<Record<string, MessageKey>>>> = {
		dayOff: {
			title: 'vendor.sheet.confirmDayOff',
			body: 'vendor.sheet.confirmDayOffBody',
			yes: 'vendor.sheet.yesDayOff',
			done: 'vendor.sheet.doneDayOff',
			doneBody: 'vendor.sheet.doneDayOffBody'
		},
		soldOut: {
			title: 'vendor.sheet.confirmSoldOut',
			body: 'vendor.sheet.confirmSoldOutBody',
			yes: 'vendor.sheet.yesSoldOut',
			done: 'vendor.sheet.doneSoldOut',
			doneBody: 'vendor.sheet.doneSoldOutBody'
		}
	};

	let dialog = $state<HTMLDialogElement>();
	let mode = $state<Mode>('dayOff');
	let step = $state<Step>('choose');
	let busy = $state(false);

	const copy = (key: string) => t(COPY[mode][key] ?? 'errors.generic');

	function open(): void {
		step = 'choose';
		dialog?.showModal();
	}

	function choose(next: Mode): void {
		mode = next;
		step = 'confirm';
	}

	function close(): void {
		dialog?.close();
	}

	async function confirm(): Promise<void> {
		busy = true;
		try {
			await (mode === 'dayOff' ? ondayoff() : onsoldout());
			step = 'done';
		} catch {
			step = 'failed';
		} finally {
			busy = false;
		}
	}

	const secondary = 'flex min-h-15.5 items-center justify-center rounded-button font-bold';
</script>

{#if available}
	<button type="button" class="{secondary} gap-2.5 bg-surface text-ink shadow-card" onclick={open}>
		<Icon name="calendarOff" />{t('vendor.sheet.open')}
	</button>
{/if}

<dialog
	bind:this={dialog}
	aria-labelledby="judul-sheet"
	class="m-0 mt-auto w-full max-w-none rounded-t-[30px] bg-surface p-5 pb-8 text-lansia text-ink backdrop:bg-black/60"
>
	<div class="mx-auto flex max-w-md flex-col gap-4">
		{#if step === 'choose'}
			<h2 id="judul-sheet" class="text-lansia-title font-extrabold">{t('vendor.sheet.title')}</h2>
			<BigChoice
				icon="calendarOff"
				tone="info"
				title={t('vendor.sheet.dayOff')}
				hint={t('vendor.sheet.dayOffHint')}
				onclick={() => {
					choose('dayOff');
				}}
			/>
			<BigChoice
				icon="store"
				tone="accent"
				title={t('vendor.sheet.soldOut')}
				hint={t('vendor.sheet.soldOutHint')}
				onclick={() => {
					choose('soldOut');
				}}
			/>
			<button type="button" class="{secondary} text-brand" onclick={close}>
				{t('vendor.sheet.cancel')}
			</button>
		{:else if step === 'confirm'}
			<h2 id="judul-sheet" class="text-lansia-title font-extrabold">{copy('title')}</h2>
			<p>{copy('body')}</p>
			<button
				type="button"
				class="{secondary} bg-danger text-on-brand"
				disabled={busy}
				onclick={() => void confirm()}
			>
				{copy('yes')}
			</button>
			<button
				type="button"
				class="{secondary} border border-line"
				onclick={() => (step = 'choose')}
			>
				{t('vendor.sheet.cancel')}
			</button>
		{:else}
			<div role="status" class="flex flex-col gap-3">
				<h2 id="judul-sheet" class="text-lansia-title font-extrabold">
					{step === 'done' ? copy('done') : t('errors.generic')}
				</h2>
				{#if step === 'done'}<p>{copy('doneBody')}</p>{/if}
			</div>
			<button type="button" class="{secondary} bg-brand text-on-brand" onclick={close}>
				{t('vendor.sheet.close')}
			</button>
		{/if}
	</div>
</dialog>
