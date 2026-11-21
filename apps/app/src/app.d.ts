/// <reference types="@unplugin-pwa/core/vanillajs" />

declare global {
	interface ImportMetaEnv {
		readonly VITE_API_MOCK?: string;
	}
}

export {};
