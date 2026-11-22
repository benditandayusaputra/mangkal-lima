import { describe, expect, it } from 'vitest';
import messages from '../i18n/id.json' with { type: 'json' };
import { deviceLabel } from './passkey';

describe('deviceLabel', () => {
	it('names common phones and computers', () => {
		expect(deviceLabel('Mozilla/5.0 (Linux; Android 14; SM-A155F) Chrome/131')).toBe('HP Android');
		expect(deviceLabel('Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X)')).toBe('iPhone');
		expect(deviceLabel('Mozilla/5.0 (Windows NT 10.0; Win64; x64)')).toBe('Windows');
	});

	it('falls back to a neutral name', () => {
		expect(deviceLabel('')).toBe(messages['passkey.device']);
	});
});
