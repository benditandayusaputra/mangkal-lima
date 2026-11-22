import { describe, expect, it } from 'vitest';
import { shiftDates, toMockRoute } from './routes';

const OK = 200;

describe('toMockRoute', () => {
	it('converts an example into an MSW route with path params', () => {
		const route = toMockRoute('reports.json', {
			method: 'PATCH',
			path: '/api/v1/me/reports/{id}',
			status: OK,
			body: { id: '1' }
		});
		expect(route).toEqual({
			method: 'patch',
			path: '/api/v1/me/reports/:id',
			status: OK,
			body: { id: '1' }
		});
	});

	it('accepts every contract example in docs/api/examples', () => {
		const examples = import.meta.glob<unknown>('../../../../../docs/api/examples/*.json', {
			eager: true,
			import: 'default'
		});
		const routes = Object.entries(examples).map(([source, example]) =>
			toMockRoute(source, example)
		);
		expect(routes.length).toBeGreaterThan(0);
		expect(routes.every((route) => route.path.startsWith('/api/v1/'))).toBe(true);
	});

	it('rejects examples without the required fields', () => {
		expect(() => toMockRoute('broken.json', { path: '/api/v1/me' })).toThrow('broken.json');
	});

	it('rejects unsupported methods', () => {
		expect(() => toMockRoute('trace.json', { method: 'TRACE', path: '/api', status: OK })).toThrow(
			'trace.json'
		);
	});
});

describe('shiftDates', () => {
	it('moves every date in an example by the same number of days', () => {
		const body = {
			date: '2026-11-25',
			days: [{ date: '2026-11-24' }],
			at: '2026-11-25T06:00:00+07:00'
		};
		expect(shiftDates(body, '2026-11-25', '2026-12-01')).toEqual({
			date: '2026-12-01',
			days: [{ date: '2026-11-30' }],
			at: '2026-12-01T06:00:00+07:00'
		});
	});

	it('leaves bodies alone when the dates already match', () => {
		const body = { date: '2026-11-25' };
		expect(shiftDates(body, '2026-11-25', '2026-11-25')).toBe(body);
	});
});
