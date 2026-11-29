import { describe, expect, it } from 'vitest';
import { returnTo, withReturn } from './return-to';

const at = (search: string) => new URL(`https://mangkal.test/masuk${search}`);

describe('returnTo', () => {
	it('returns to a known page', () => {
		expect(returnTo(at('?next=/peta'))).toBe('/(public)/peta');
	});

	it('ignores other sites and unknown pages', () => {
		expect(returnTo(at('?next=//evil.test'))).toBeUndefined();
		expect(returnTo(at('?next=https://evil.test'))).toBeUndefined();
		expect(returnTo(at('?next=/admin'))).toBeUndefined();
		expect(returnTo(at(''))).toBeUndefined();
	});
});

describe('withReturn', () => {
	it('adds the page to come back to', () => {
		expect(withReturn('/masuk', '/peta')).toBe('/masuk?next=%2Fpeta');
	});
});
