import messages from '#lib/i18n/id.json' with { type: 'json' };
import { t, type MessageKey } from '#lib/i18n/messages.ts';

export interface MetricRow {
	readonly key: string;
	readonly label: string;
	readonly value: number;
	readonly share: number;
}

function isMessageKey(key: string): key is MessageKey {
	return Object.hasOwn(messages, key);
}

export function metricLabel(key: string): string {
	const messageKey = `metric.${key}`;
	return isMessageKey(messageKey) ? t(messageKey) : key;
}

export function metricRows(metrics: Readonly<Record<string, number>>): MetricRow[] {
	const values = Object.values(metrics).map(Math.abs);
	const largest = Math.max(1, ...values);
	return Object.entries(metrics).map(([key, value]) => ({
		key,
		label: metricLabel(key),
		value,
		share: Math.abs(value) / largest
	}));
}
