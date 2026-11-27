import { messageOr } from '#lib/i18n/messages.ts';

export interface MetricRow {
	readonly key: string;
	readonly label: string;
	readonly value: number;
	readonly share: number;
	readonly count: boolean;
}

const COUNT_METRICS: ReadonlySet<string> = new Set(['INTERVIEWS']);

export function metricLabel(key: string): string {
	return messageOr(`metric.${key}`, key);
}

export function metricRows(metrics: Readonly<Record<string, number>>): MetricRow[] {
	const entries = Object.entries(metrics);
	const values = entries.filter(([key]) => !COUNT_METRICS.has(key)).map(([, value]) => value);
	const largest = Math.max(1, ...values.map(Math.abs));
	return entries.map(([key, value]) => {
		const count = COUNT_METRICS.has(key);
		return {
			key,
			label: metricLabel(key),
			value,
			count,
			share: count ? 0 : Math.abs(value) / largest
		};
	});
}
