import { api } from '#lib/api/client.ts';
import type { components } from '../../api/schema';

export type MapMeta = components['schemas']['MapMeta'];
export type HeatCell = components['schemas']['HeatCell'];
export type CellExplanation = components['schemas']['CellExplanation'];
export type ProductType = components['schemas']['ProductType'];
export type DayType = MapMeta['dayTypes'][number];

export interface HeatFilter {
	readonly product: ProductType;
	readonly dayType: DayType;
	readonly hour: number;
}

function present<T>(data: T | undefined): T {
	if (data === undefined) throw new Error('Empty API response');
	return data;
}

export async function fetchMeta(): Promise<MapMeta> {
	const { data } = await api.GET('/api/v1/map/meta');
	return present(data);
}

export async function fetchHeat(filter: HeatFilter): Promise<readonly HeatCell[]> {
	const { data } = await api.GET('/api/v1/map/heat', { params: { query: filter } });
	return present(data).cells;
}

export async function fetchCell(cell: string, filter: HeatFilter): Promise<CellExplanation> {
	const { data } = await api.GET('/api/v1/map/cells/{cell}', {
		params: { path: { cell }, query: filter }
	});
	return present(data);
}
