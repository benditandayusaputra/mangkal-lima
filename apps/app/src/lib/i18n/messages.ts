import messages from './id.json';

export type MessageKey = keyof typeof messages;
export type MessageParams = Readonly<Record<string, string | number>>;

const PLACEHOLDER = /\{\{(\w+)\}\}/g;

export function t(key: MessageKey, params: MessageParams = {}): string {
	return messages[key].replace(PLACEHOLDER, (placeholder, name: string) =>
		String(params[name] ?? placeholder)
	);
}
