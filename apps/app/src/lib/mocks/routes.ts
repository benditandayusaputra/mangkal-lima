const METHODS = ['get', 'post', 'put', 'patch', 'delete'] as const;

export type MockMethod = (typeof METHODS)[number];

export interface MockRoute {
	readonly method: MockMethod;
	readonly path: string;
	readonly status: number;
	readonly body: unknown;
}

const PATH_PARAM = /\{(\w+)\}/g;

function isMethod(value: string): value is MockMethod {
	return (METHODS as readonly string[]).includes(value);
}

function isRecord(value: unknown): value is Record<string, unknown> {
	return typeof value === 'object' && value !== null;
}

export function toMockRoute(source: string, example: unknown): MockRoute {
	if (
		!isRecord(example) ||
		typeof example.method !== 'string' ||
		typeof example.path !== 'string' ||
		typeof example.status !== 'number'
	) {
		throw new Error(`Invalid API example: ${source}`);
	}
	const method = example.method.toLowerCase();
	if (!isMethod(method)) throw new Error(`Unsupported method in API example: ${source}`);
	return {
		method,
		path: example.path.replace(PATH_PARAM, ':$1'),
		status: example.status,
		body: example.body
	};
}

export const EXAMPLE_ANCHOR_DATE = '2026-11-25';

const ISO_DATE = /\d{4}-\d{2}-\d{2}/g;
const DATE_LENGTH = 10;

function utcDay(date: string): number {
	return Date.parse(`${date}T00:00:00Z`);
}

export function shiftDates(body: unknown, fromDate: string, toDate: string): unknown {
	const offset = utcDay(toDate) - utcDay(fromDate);
	if (offset === 0 || body === undefined) return body;
	const shifted = JSON.stringify(body).replace(ISO_DATE, (date) =>
		new Date(utcDay(date) + offset).toISOString().slice(0, DATE_LENGTH)
	);
	return JSON.parse(shifted) as unknown;
}
