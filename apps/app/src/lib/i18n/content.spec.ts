import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import messages from './id.json' with { type: 'json' };

const PRD = readFileSync(new URL('../../../../../docs/prd.md', import.meta.url), 'utf8');
const SIMULATOR = readFileSync(new URL('../mocks/sim-engine.ts', import.meta.url), 'utf8');
const MAX_WORDS = 15;
const VENDOR_FACING = ['vendor.', 'link.', 'passkey.', 'errors.', 'reason.', 'report.', 'outcome.'];
const JARGON =
	/\b(sel|skor|algoritma|api|server|token|error|http|json|database|cache|login|password|url|webauthn|passkey|h3|koordinat)\b/i;
const PLACEHOLDER = /\{\{\w+\}\}|\$\{\w+\}/g;

const vendorMessages = Object.entries(messages).filter(([key]) =>
	VENDOR_FACING.some((prefix) => key.startsWith(prefix))
);

function tableRows(title: string): string[] {
	const start = PRD.indexOf(title);
	const end = PRD.indexOf('\n\n', PRD.indexOf('| ---', start));
	return PRD.slice(start, end)
		.split('\n')
		.filter((line) => line.startsWith('|') && !line.startsWith('| ---'))
		.slice(1)
		.map((line) => line.split('|')[2]?.trim() ?? '');
}

function sentences(cell: string): string[] {
	return cell
		.replaceAll('\\[', '[')
		.replaceAll('\\]', ']')
		.split(/\[([^\]]+)\]/)
		.flatMap((part) => part.split(/(?<=[.?!])\s+/))
		.map((part) => part.replace(/^"|"$/g, '').trim())
		.filter(Boolean);
}

function pattern(sentence: string): RegExp {
	const escaped = sentence.replace(/[.?!]$/, '').replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
	return new RegExp(escaped.replace(/\\\{\\\{\w+\\\}\\\}/g, '.+'));
}

const corpus = [...Object.values(messages), SIMULATOR.replaceAll('${call}', 'Pak')]
	.join('\n')
	.replace(PLACEHOLDER, 'X');

describe('content follows PRD section 9', () => {
	it('uses every key website microcopy', () => {
		const expected = tableRows('**Microcopy website kunci**').flatMap(sentences);
		expect(expected.length).toBeGreaterThan(30);
		expect(expected.filter((sentence) => !pattern(sentence).test(corpus))).toEqual([]);
	});

	it('keeps vendor sentences to fifteen words at most', () => {
		const long = vendorMessages.flatMap(([key, text]) =>
			text
				.split(/(?<=[.?!])\s+/)
				.filter((sentence) => sentence.split(/\s+/).length > MAX_WORDS)
				.map((sentence) => `${key}: ${sentence}`)
		);
		expect(long).toEqual([]);
	});

	it('avoids technical words in vendor and error messages', () => {
		expect(vendorMessages.filter(([, text]) => JARGON.test(text)).map(([key]) => key)).toEqual([]);
	});
});
