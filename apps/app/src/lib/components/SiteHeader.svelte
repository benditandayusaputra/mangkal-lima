<script lang="ts">
	import { resolve } from '$app/paths';
	import { t } from '#lib/i18n/messages.ts';
</script>

<header class="bg-brand text-on-brand">
	<div class="mx-auto flex max-w-3xl items-center gap-2 p-4">
		<img src="/favicon.svg" alt="" width="32" height="32" />
		<a
			href={resolve('/(public)')}
			class="text-xl font-extrabold tracking-tight text-on-brand hover:text-on-brand"
		>
			{t('app.name')}
		</a>
	</div>
</header>
