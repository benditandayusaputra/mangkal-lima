import type { MessageKey } from '#lib/i18n/messages.ts';

export const ERROR_CODES = [
	'VALIDATION_FAILED',
	'UNAUTHENTICATED',
	'FORBIDDEN',
	'NOT_FOUND',
	'CONFLICT',
	'RATE_LIMITED',
	'LINK_EXPIRED',
	'OUTSIDE_SERVICE_AREA',
	'NO_FEASIBLE_PLAN',
	'UPSTREAM_UNAVAILABLE',
	'PASSKEY_REQUIRED',
	'REASON_WINDOW_CLOSED'
] as const;

export type ErrorCode = (typeof ERROR_CODES)[number];

const MESSAGE_KEY_BY_CODE: Readonly<Record<ErrorCode, MessageKey>> = {
	VALIDATION_FAILED: 'errors.validationFailed',
	UNAUTHENTICATED: 'errors.unauthenticated',
	FORBIDDEN: 'errors.forbidden',
	NOT_FOUND: 'errors.notFound',
	CONFLICT: 'errors.conflict',
	RATE_LIMITED: 'errors.rateLimited',
	LINK_EXPIRED: 'errors.linkExpired',
	OUTSIDE_SERVICE_AREA: 'errors.outsideServiceArea',
	NO_FEASIBLE_PLAN: 'errors.noFeasiblePlan',
	UPSTREAM_UNAVAILABLE: 'errors.upstreamUnavailable',
	PASSKEY_REQUIRED: 'errors.passkeyRequired',
	REASON_WINDOW_CLOSED: 'errors.reasonWindowClosed'
};

const UNKNOWN_CODE = 'UNKNOWN';

export interface FieldError {
	readonly field: string;
	readonly message: string;
}

export class ApiError extends Error {
	constructor(
		readonly status: number,
		readonly code: string,
		readonly fieldErrors: readonly FieldError[] = []
	) {
		super(code);
		this.name = 'ApiError';
	}
}

function isErrorCode(code: string): code is ErrorCode {
	return Object.hasOwn(MESSAGE_KEY_BY_CODE, code);
}

export function messageKeyForCode(code: string): MessageKey {
	return isErrorCode(code) ? MESSAGE_KEY_BY_CODE[code] : 'errors.generic';
}

function isRecord(value: unknown): value is Record<string, unknown> {
	return typeof value === 'object' && value !== null;
}

function toFieldErrors(value: unknown): FieldError[] {
	if (!Array.isArray(value)) return [];
	return value.filter(
		(item): item is FieldError =>
			isRecord(item) && typeof item.field === 'string' && typeof item.message === 'string'
	);
}

export async function toApiError(response: Response): Promise<ApiError> {
	const isJson = response.headers.get('content-type')?.includes('json') ?? false;
	if (!isJson) return new ApiError(response.status, UNKNOWN_CODE);
	const body: unknown = await response.json();
	if (!isRecord(body) || typeof body.code !== 'string') {
		return new ApiError(response.status, UNKNOWN_CODE);
	}
	return new ApiError(response.status, body.code, toFieldErrors(body.errors));
}
