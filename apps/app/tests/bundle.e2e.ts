import { readFileSync } from 'node:fs';
import { gzipSync } from 'node:zlib';
import { expect, test } from '@playwright/test';

interface Chunk {
	readonly file: string;
	readonly isEntry?: boolean;
	readonly imports?: readonly string[];
}

type Manifest = Readonly<Record<string, Chunk>>;

const ROOT = new URL('../.svelte-kit/', import.meta.url);
const CLIENT = new URL('output/client/', ROOT);
const NODES = '.svelte-kit/generated/build/client-optimized/nodes/';
const KIB = 1024;
const VENDOR_BUDGET_KIB = 80;
const ROOT_LAYOUT = 0;
const HEAVY_CODE = /maplibregl-|cellToBoundary/;

function readBuild(): { manifest: Manifest; routes: Map<string, number[]> } {
	const manifest = JSON.parse(
		readFileSync(new URL('.vite/manifest.json', CLIENT), 'utf8')
	) as Manifest;
	const app = readFileSync(new URL('generated/build/client-optimized/app.js', ROOT), 'utf8');
	const routes = new Map<string, number[]>();
	for (const [, id, leaf, layouts] of app.matchAll(/"([^"]+)": \[(\d+),\[([\d,]*)\]/g)) {
		const layoutNodes = (layouts ?? '').split(',').filter(Boolean).map(Number);
		routes.set(id ?? '', [ROOT_LAYOUT, ...layoutNodes, Number(leaf)]);
	}
	return { manifest, routes };
}

function entryKeys(manifest: Manifest, nodes: readonly number[]): string[] {
	const keys = Object.keys(manifest);
	const start = keys.filter((key) => manifest[key]?.isEntry && key.includes('client/entry'));
	const app = keys.filter((key) => key.endsWith('client-optimized/app.js'));
	return [...start, ...app, ...nodes.map((node) => `${NODES}${String(node)}.js`)];
}

function staticClosure(manifest: Manifest, keys: readonly string[]): Set<string> {
	const seen = new Set<string>();
	const queue = [...keys];
	for (let key = queue.pop(); key !== undefined; key = queue.pop()) {
		if (seen.has(key)) continue;
		seen.add(key);
		queue.push(...(manifest[key]?.imports ?? []));
	}
	return seen;
}

function source(manifest: Manifest, key: string): string {
	const file = manifest[key]?.file ?? '';
	return file.endsWith('.js') ? readFileSync(new URL(file, CLIENT), 'utf8') : '';
}

test('every route is found in the build manifest', () => {
	const { manifest, routes } = readBuild();
	expect(routes.get('/(vendor)/p')).toBeDefined();
	for (const nodes of routes.values()) {
		for (const key of entryKeys(manifest, nodes)) expect(manifest[key], key).toBeDefined();
	}
});

test(`the initial JS of /p stays under ${String(VENDOR_BUDGET_KIB)} KB gzip`, () => {
	const { manifest, routes } = readBuild();
	const closure = staticClosure(manifest, entryKeys(manifest, routes.get('/(vendor)/p') ?? []));
	const bytes = [...closure]
		.map((key) => source(manifest, key))
		.filter(Boolean)
		.reduce((sum, code) => sum + gzipSync(code).length, 0);
	const size = bytes / KIB;
	test.info().annotations.push({ type: 'size', description: `/p ${size.toFixed(1)} KB gzip` });
	expect(size).toBeLessThanOrEqual(VENDOR_BUDGET_KIB);
});

test('MapLibre and h3-js are never loaded up front', () => {
	const { manifest, routes } = readBuild();
	const heavy = Object.keys(manifest).filter((key) => HEAVY_CODE.test(source(manifest, key)));
	expect(heavy.length).toBeGreaterThan(0);
	for (const [id, nodes] of routes) {
		const closure = staticClosure(manifest, entryKeys(manifest, nodes));
		expect(
			heavy.filter((key) => closure.has(key)),
			id
		).toEqual([]);
	}
});
