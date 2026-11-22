import prettier from 'eslint-config-prettier';
import path from 'node:path';
import js from '@eslint/js';
import svelte from 'eslint-plugin-svelte';
import { defineConfig, includeIgnoreFile } from 'eslint/config';
import globals from 'globals';
import ts from 'typescript-eslint';

const gitignorePath = path.resolve(import.meta.dirname, '.gitignore');

export default defineConfig(
	includeIgnoreFile(gitignorePath),
	{ ignores: ['src/lib/api/schema.d.ts', 'static/**', 'playwright-report/**', 'test-results/**'] },
	js.configs.recommended,
	ts.configs.strictTypeChecked,
	svelte.configs.recommended,
	prettier,
	svelte.configs.prettier,
	{
		languageOptions: {
			parserOptions: { projectService: true },
			globals: { ...globals.browser, ...globals.node }
		},
		rules: {
			'no-undef': 'off',
			'@typescript-eslint/no-explicit-any': 'error',
			'@typescript-eslint/no-non-null-assertion': 'error',
			'prefer-const': ['error', { destructuring: 'all' }],
			'max-lines': ['error', { max: 300, skipBlankLines: true }],
			'max-lines-per-function': ['error', { max: 30, skipBlankLines: true, skipComments: true }],
			'max-params': ['error', 4],
			complexity: ['error', 10],
			'max-depth': ['error', 3],
			'no-magic-numbers': ['error', { ignore: [0, 1, -1], ignoreArrayIndexes: true }],
			'no-warning-comments': 'error',
			'svelte/no-at-html-tags': 'error'
		}
	},
	{
		files: ['**/*.svelte', '**/*.svelte.ts'],
		languageOptions: {
			parserOptions: {
				projectService: true,
				extraFileExtensions: ['.svelte'],
				parser: ts.parser
			}
		}
	},
	{
		files: ['**/*.svelte'],
		rules: { 'max-lines': ['error', { max: 200, skipBlankLines: true }] }
	},
	{
		files: ['**/*.spec.ts', 'tests/**', '*.config.{js,ts}'],
		rules: { 'no-magic-numbers': 'off', 'max-lines-per-function': 'off' }
	}
);
