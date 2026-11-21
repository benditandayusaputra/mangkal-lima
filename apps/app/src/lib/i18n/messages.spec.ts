import { describe, expect, it } from 'vitest';
import messages from './id.json';
import { t } from './messages';

const EM_DASH = String.fromCodePoint(0x2014);

describe('t', () => {
	it('returns the message for a key', () => {
		expect(t('app.name')).toBe('Mangkal');
	});

	it('leaves messages without placeholders unchanged', () => {
		expect(t('errors.generic', { jam: '06.00' })).toBe('Ada gangguan sebentar.');
	});

	it('contains no em dash in any message', () => {
		expect(Object.values(messages).filter((text) => text.includes(EM_DASH))).toEqual([]);
	});
});
