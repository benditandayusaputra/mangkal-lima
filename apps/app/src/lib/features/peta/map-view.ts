import 'maplibre-gl/dist/maplibre-gl.css';
import type { FeatureCollection, Polygon } from 'geojson';
import { cellToBoundary } from 'h3-js';
import {
	AttributionControl,
	Map as MapLibreMap,
	NavigationControl,
	setWorkerUrl,
	type ExpressionSpecification,
	type GeoJSONSource
} from 'maplibre-gl';
import workerUrl from 'maplibre-gl/dist/maplibre-gl-worker.mjs?url';
import { HEAT_BUCKETS, heatThresholds, type ScoredCell } from './ranking';

const SOURCE_ID = 'heat';
const FILL_LAYER = 'heat-fill';
const OUTLINE_LAYER = 'heat-selected';
const FILL_OPACITY = 0.72;
const OUTLINE_WIDTH = 3;
const NO_CELL = '';

setWorkerUrl(workerUrl);

export interface HeatMapOptions {
	readonly container: HTMLElement;
	readonly styleUrl: string;
	readonly bounds: readonly [number, number, number, number];
	readonly attributions: readonly string[];
	readonly onSelect: (cell: string) => void;
}

export interface HeatMapView {
	showCells(cells: readonly ScoredCell[]): void;
	highlight(cell: string | undefined): void;
	destroy(): void;
}

type CellFeatures = FeatureCollection<Polygon, ScoredCell>;

export function toFeatures(cells: readonly ScoredCell[]): CellFeatures {
	return {
		type: 'FeatureCollection',
		features: cells.map(({ cell, score }) => ({
			type: 'Feature',
			properties: { cell, score },
			geometry: { type: 'Polygon', coordinates: [cellToBoundary(cell, true)] }
		}))
	};
}

function token(name: string): string {
	return getComputedStyle(document.documentElement).getPropertyValue(name).trim();
}

function fillColor(): ExpressionSpecification {
	const colors = Array.from({ length: HEAT_BUCKETS }, (_, index) =>
		token(`--color-heat-${String(index + 1)}`)
	);
	const [first = '', ...rest] = colors;
	const steps = heatThresholds().flatMap((threshold, index) => [threshold, rest[index] ?? first]);
	return ['step', ['get', 'score'], first, ...steps];
}

function addLayers(map: MapLibreMap, data: CellFeatures): void {
	map.addSource(SOURCE_ID, { type: 'geojson', data });
	map.addLayer({
		id: FILL_LAYER,
		type: 'fill',
		source: SOURCE_ID,
		paint: { 'fill-color': fillColor(), 'fill-opacity': FILL_OPACITY }
	});
	map.addLayer({
		id: OUTLINE_LAYER,
		type: 'line',
		source: SOURCE_ID,
		filter: selectionFilter(NO_CELL),
		paint: { 'line-color': token('--color-ink'), 'line-width': OUTLINE_WIDTH }
	});
}

function listenForSelection(map: MapLibreMap, onSelect: (cell: string) => void): void {
	map.on('click', FILL_LAYER, (event) => {
		const cell: unknown = event.features?.[0]?.properties.cell;
		if (typeof cell === 'string') onSelect(cell);
	});
	map.on('mouseenter', FILL_LAYER, () => (map.getCanvas().style.cursor = 'pointer'));
	map.on('mouseleave', FILL_LAYER, () => (map.getCanvas().style.cursor = ''));
}

function createMap(options: HeatMapOptions): MapLibreMap {
	const map = new MapLibreMap({
		container: options.container,
		style: options.styleUrl,
		bounds: [...options.bounds],
		attributionControl: false
	});
	map.addControl(
		new AttributionControl({ compact: true, customAttribution: [...options.attributions] })
	);
	map.once('load', () => {
		options.container
			.querySelector('.maplibregl-ctrl-attrib')
			?.classList.remove('maplibregl-compact-show');
	});
	map.addControl(new NavigationControl({ showCompass: false }), 'bottom-right');
	listenForSelection(map, options.onSelect);
	return map;
}

function selectionFilter(cell: string): ExpressionSpecification {
	return ['==', ['get', 'cell'], cell];
}

export function createHeatMap(options: HeatMapOptions): HeatMapView {
	const map = createMap(options);
	let data = toFeatures([]);
	let selected = NO_CELL;
	map.on('load', () => {
		addLayers(map, data);
		map.setFilter(OUTLINE_LAYER, selectionFilter(selected));
	});
	return {
		showCells(cells) {
			data = toFeatures(cells);
			void map.getSource<GeoJSONSource>(SOURCE_ID)?.setData(data);
		},
		highlight(cell) {
			selected = cell ?? NO_CELL;
			if (map.getLayer(OUTLINE_LAYER)) map.setFilter(OUTLINE_LAYER, selectionFilter(selected));
		},
		destroy() {
			map.remove();
		}
	};
}
