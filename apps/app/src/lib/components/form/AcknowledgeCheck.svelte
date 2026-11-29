<script lang="ts">
	interface Props {
		readonly id: string;
		readonly label: string;
		readonly large?: boolean;
		checked: boolean;
	}

	let { id, label, large = false, checked = $bindable() }: Props = $props();
</script>

<label
	for={id}
	class="flex cursor-pointer items-start gap-3 rounded-card border-[1.5px] border-danger/40 bg-danger-tint p-4 font-semibold hover:border-danger {large
		? 'min-h-15'
		: ''}"
>
	<input
		{id}
		type="checkbox"
		bind:checked
		class="mt-0.5 flex-none accent-danger {large ? 'size-7' : 'size-5'}"
	/>
	<span>{label}</span>
</label>
