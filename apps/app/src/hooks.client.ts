import type { ClientInit } from '@sveltejs/kit/hooks';

export const init: ClientInit = async () => {
	if (import.meta.env.VITE_API_MOCK === '1') {
		const { startMocking } = await import('#lib/mocks/browser.ts');
		await startMocking();
		return;
	}
	if (import.meta.env.PROD) {
		const { registerSW } = await import('virtual:pwa-register');
		registerSW({ immediate: true });
	}
};
