import tailwindcss from '@tailwindcss/vite';
import adapter from '@sveltejs/adapter-static';
import { withPwa } from '@vite-pwa/sveltekit';
import { defineConfig } from 'vitest/config';
import messages from './src/lib/i18n/id.json' with { type: 'json' };

const BACKEND_URL = 'http://localhost:8080';
const SPA_FALLBACK = '200.html';
const AUDIO_CACHE_MAX_ENTRIES = 20;
const PRECACHE_MAX_FILE_BYTES = 512 * 1024;
const BACKEND_PATHS = ['/api', '/media', '/webhooks', '/webauthn', '/login/webauthn'];

const proxy = Object.fromEntries(BACKEND_PATHS.map((path) => [path, BACKEND_URL]));

export default defineConfig({
	plugins: [
		tailwindcss(),
		withPwa(
			{
				compilerOptions: {
					runes: ({ filename }) =>
						filename.split(/[/\\]/).includes('node_modules') ? undefined : true
				},
				adapter: adapter({ fallback: SPA_FALLBACK })
			},
			{
				registerType: 'autoUpdate',
				base: '/',
				scope: '/',
				injectRegister: false,
				maximumFileSizeToCacheInBytes: PRECACHE_MAX_FILE_BYTES,
				throwMaximumFileSizeToCacheInBytes: false,
				kit: { adapterFallback: SPA_FALLBACK, spa: true },
				manifest: {
					name: messages['app.name'],
					short_name: messages['app.name'],
					description: messages['app.description'],
					lang: 'id',
					start_url: '/p',
					scope: '/',
					display: 'standalone',
					background_color: '#F4F6F5',
					theme_color: '#075A4F',
					icons: [
						{ src: '/icons/icon-192.png', sizes: '192x192', type: 'image/png' },
						{ src: '/icons/icon-512.png', sizes: '512x512', type: 'image/png' },
						{
							src: '/icons/icon-512.png',
							sizes: '512x512',
							type: 'image/png',
							purpose: 'maskable'
						}
					]
				},
				generateSW: {
					navigateFallbackDenylist: [
						/^\/api\//,
						/^\/media\//,
						/^\/webhooks\//,
						/^\/webauthn\//,
						/^\/login\//
					],
					globIgnores: ['**/mockServiceWorker.js'],
					runtimeCaching: [
						{
							urlPattern: /\/api\/v1\/me\/plan(\/audio)?(\?.*)?$/,
							handler: 'NetworkFirst',
							method: 'GET',
							options: { cacheName: 'mangkal-plan' }
						},
						{
							urlPattern: /\/media\/audio\//,
							handler: 'CacheFirst',
							method: 'GET',
							options: {
								cacheName: 'mangkal-audio',
								matchOptions: { ignoreSearch: true },
								expiration: { maxEntries: AUDIO_CACHE_MAX_ENTRIES }
							}
						}
					]
				}
			}
		)
	],
	server: {
		proxy,
		fs: { allow: ['../../docs/api'] }
	},
	test: {
		expect: { requireAssertions: true },
		environment: 'node',
		include: ['src/**/*.{test,spec}.ts']
	}
});
