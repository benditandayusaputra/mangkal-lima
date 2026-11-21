import { describe, expect, it } from 'vitest';
import { ApiError, ERROR_CODES, messageKeyForCode, toApiError } from './errors';

const UNPROCESSABLE = 422;
const BAD_GATEWAY = 502;

function problem(body: unknown): Response {
	return new Response(JSON.stringify(body), {
		status: UNPROCESSABLE,
		headers: { 'content-type': 'application/problem+json' }
	});
}

describe('messageKeyForCode', () => {
	it('maps every PRD error code to its own message', () => {
		const keys = ERROR_CODES.map(messageKeyForCode);
		expect(keys).not.toContain('errors.generic');
		expect(new Set(keys).size).toBe(ERROR_CODES.length);
	});

	it.each(['NOT_IMPLEMENTED', 'INTERNAL_ERROR', 'SOMETHING_NEW'])(
		'falls back to the generic message for %s',
		(code) => {
			expect(messageKeyForCode(code)).toBe('errors.generic');
		}
	);
});

describe('toApiError', () => {
	it('reads code and field errors from problem+json', async () => {
		const fieldError = { field: 'workStart', message: 'Jam mulai harus sebelum jam selesai' };
		const error = await toApiError(
			problem({ code: 'VALIDATION_FAILED', errors: [fieldError, 'bukan galat kolom'] })
		);
		expect(error).toBeInstanceOf(ApiError);
		expect(error.status).toBe(UNPROCESSABLE);
		expect(error.code).toBe('VALIDATION_FAILED');
		expect(error.fieldErrors).toEqual([fieldError]);
	});

	it('uses UNKNOWN when the body is not JSON', async () => {
		const error = await toApiError(new Response('<html></html>', { status: BAD_GATEWAY }));
		expect(error.code).toBe('UNKNOWN');
		expect(error.status).toBe(BAD_GATEWAY);
	});

	it('uses UNKNOWN when the JSON has no code', async () => {
		expect((await toApiError(problem({ title: 'Data tidak valid' }))).code).toBe('UNKNOWN');
	});
});
