import { readFileSync, readdirSync } from 'node:fs';
import type { Page, Request, Route } from '@playwright/test';

export interface Example {
	readonly method: string;
	readonly path: string;
	readonly status: number;
	readonly body: unknown;
}

const EXAMPLES_DIR = new URL('../../../docs/api/examples/', import.meta.url);

export function readExamples(prefix: string): Example[] {
	return readdirSync(EXAMPLES_DIR)
		.filter((name) => name.startsWith(prefix))
		.map((name) => JSON.parse(readFileSync(new URL(name, EXAMPLES_DIR), 'utf8')) as Example);
}

export const PLAN_DAY = '2026-11-25';
export const SECOND_STOP = '01936b2e-8c1f-7a3e-9d10-3f2b5c7a9e03';

export interface ApiCall {
	readonly method: string;
	readonly path: string;
	readonly body: unknown;
}

function toPattern(path: string): RegExp {
	return new RegExp(`${path.replace(/\{\w+\}/g, '[^/?]+')}(\\?.*)?$`);
}

export async function mockVendorApi(page: Page): Promise<ApiCall[]> {
	const calls: ApiCall[] = [];
	await page.clock.setFixedTime(new Date(`${PLAN_DAY}T10:35:00+07:00`));
	await page.route('**/api/v1/auth/me', (route) =>
		route.fulfill({
			json: {
				id: 'u1',
				role: 'VENDOR',
				displayName: 'Pak Darto',
				hasPasskey: false,
				passkeyRequired: false
			}
		})
	);
	await routeExamples(page, [...readExamples('me-'), ...readExamples('auth-passkey')], calls);
	return calls;
}

function requestBody(request: Request): unknown {
	try {
		return request.postDataJSON() as unknown;
	} catch {
		return request.postData();
	}
}

export async function routeExamples(
	page: Page,
	examples: readonly Example[],
	calls: ApiCall[]
): Promise<void> {
	for (const example of examples) {
		await page.route(toPattern(example.path), (route: Route) => {
			const request = route.request();
			if (request.method() !== example.method) return route.fallback();
			calls.push({
				method: request.method(),
				path: new URL(request.url()).pathname,
				body: requestBody(request)
			});
			if (example.status === 204 || example.body === null)
				return route.fulfill({ status: example.status });
			return route.fulfill({ status: example.status, json: example.body });
		});
	}
}

export function problem(status: number, code: string) {
	return {
		status,
		contentType: 'application/problem+json',
		body: JSON.stringify({ status, code })
	};
}
