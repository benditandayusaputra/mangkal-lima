<script lang="ts" module>
	export interface Choice<Option extends string> {
		readonly value: Option;
		readonly label: string;
		readonly hint?: string;
	}
</script>

<script lang="ts" generics="Value extends string">
	interface Props {
		readonly name: string;
		readonly legend: string;
		readonly choices: readonly Choice<Value>[];
		readonly error?: string;
		value: Value | undefined;
	}

	let { value = $bindable(), ...group }: Props = $props();
</script>

<fieldset
	class="flex flex-col gap-2"
	aria-describedby={group.error ? `${group.name}-error` : undefined}
>
	<legend class="mb-2 font-bold">{group.legend}</legend>
	<div class="flex flex-wrap gap-2">
		{#each group.choices as choice (choice.value)}
			<label
				class="flex min-h-12 cursor-pointer flex-col justify-center rounded-xl border-[1.5px] border-line bg-surface px-4 py-2 has-checked:border-brand has-checked:bg-brand-soft has-checked:text-brand has-focus-visible:outline-3 has-focus-visible:outline-offset-3 has-focus-visible:outline-focus"
			>
				<input
					type="radio"
					name={group.name}
					value={choice.value}
					bind:group={value}
					class="sr-only"
				/>
				<span class="font-bold">{choice.label}</span>
				{#if choice.hint}
					<span class="text-sm text-ink-muted">{choice.hint}</span>
				{/if}
			</label>
		{/each}
	</div>
	{#if group.error}
		<p id="{group.name}-error" class="text-sm font-bold text-danger">{group.error}</p>
	{/if}
</fieldset>
