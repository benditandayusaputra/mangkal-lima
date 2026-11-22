<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';

	interface Props {
		readonly id: string;
		readonly label: string;
		readonly hint?: string;
		readonly error?: string;
		readonly type?: HTMLInputAttributes['type'];
		readonly autocomplete?: HTMLInputAttributes['autocomplete'];
		readonly inputmode?: HTMLInputAttributes['inputmode'];
		readonly required?: boolean;
		readonly minlength?: number;
		readonly maxlength?: number;
		value: string;
	}

	let { value = $bindable(), ...field }: Props = $props();

	const describedBy = $derived(
		[field.hint ? `${field.id}-hint` : '', field.error ? `${field.id}-error` : '']
			.filter(Boolean)
			.join(' ') || undefined
	);
</script>

<div class="flex flex-col gap-1.5">
	<label for={field.id} class="font-bold">{field.label}</label>
	{#if field.hint}
		<p id="{field.id}-hint" class="text-sm text-ink-muted">{field.hint}</p>
	{/if}
	<input
		id={field.id}
		type={field.type ?? 'text'}
		autocomplete={field.autocomplete}
		inputmode={field.inputmode}
		required={field.required ?? false}
		minlength={field.minlength}
		maxlength={field.maxlength}
		bind:value
		aria-invalid={field.error ? 'true' : undefined}
		aria-describedby={describedBy}
		class="min-h-13 w-full rounded-xl border-[1.5px] bg-surface px-4 text-[17px] text-ink {field.error
			? 'border-danger'
			: 'border-line'}"
	/>
	{#if field.error}
		<p id="{field.id}-error" class="text-sm font-bold text-danger">{field.error}</p>
	{/if}
</div>
