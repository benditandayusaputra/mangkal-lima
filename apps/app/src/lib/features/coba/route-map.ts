import 'maplibre-gl/dist/maplibre-gl.css';
import type { Feature, FeatureCollection, LineString } from 'geojson';
import {
	AttributionControl,
	LngLatBounds,
	Map as MapLibreMap,
	Marker,
	NavigationControl,
	setWorkerUrl,
	type GeoJSONSource
} from 'maplibre-gl';
import workerUrl from 'maplibre-gl/dist/maplibre-gl-worker.mjs?url';
import { mainStops } from '#lib/features/pedagang/timeline.ts';
import type { Plan, PlanStop } from '#lib/features/pedagang/vendor-api.ts';

setWorkerUrl(workerUrl);

const SOURCE_ID = 'route';
const MAIN_LAYER = 'route-main';
const LINE_WIDTH = 4;
const BACKUP_MARK = 'C';
const FIT_PADDING = 48;
const FIT_MAX_ZOOM = 15;
const FOCUS_ZOOM = 16;

const PIN =
	'flex items-center justify-center rounded-full border-2 border-white font-bold shadow-raised';
const MAIN_PIN = `${PIN} size-8 bg-brand text-sm text-on-brand`;
const BACKUP_PIN = `${PIN} size-6 bg-info text-xs text-white`;

export interface RouteMapOptions {
	readonly container: HTMLElement;
	readonly styleUrl: string;
	readonly bounds: readonly [number, number, number, number];
	readonly attributions: readonly string[];
}

export interface RouteMapView {
	show(plan: Plan): void;
	focus(stop: PlanStop): void;
	destroy(): void;
}

type RouteFeatures = FeatureCollection<LineString, { route: string }>;

function line(stops: readonly PlanStop[], route: string): Feature<LineString, { route: string }> {
	return {
		type: 'Feature',
		properties: { route },
		geometry: { type: 'LineString', coordinates: stops.map((stop) => [stop.lng, stop.lat]) }
	};
}

function routeData(plan: Plan | undefined): RouteFeatures {
	if (plan === undefined) return { type: 'FeatureCollection', features: [] };
	return {
		type: 'FeatureCollection',
		features: [line(mainStops(plan), 'MAIN')]
	};
}

function token(name: string): string {
	return getComputedStyle(document.documentElement).getPropertyValue(name).trim();
}

function addLayers(map: MapLibreMap, data: RouteFeatures): void {
	map.addSource(SOURCE_ID, { type: 'geojson', data });
	map.addLayer({
		id: MAIN_LAYER,
		type: 'line',
		source: SOURCE_ID,
		filter: ['==', ['get', 'route'], 'MAIN'],
		paint: { 'line-color': token('--color-brand'), 'line-width': LINE_WIDTH }
	});
}

interface PinSpec {
	readonly point: { readonly lat: number; readonly lng: number };
	readonly className: string;
	readonly mark: string;
}

function pin(map: MapLibreMap, { point, className, mark }: PinSpec): Marker {
	const element = document.createElement('span');
	element.className = className;
	element.textContent = mark;
	element.setAttribute('aria-hidden', 'true');
	return new Marker({ element }).setLngLat([point.lng, point.lat]).addTo(map);
}

function pins(map: MapLibreMap, plan: Plan): Marker[] {
	const main = mainStops(plan).map((stop) =>
		pin(map, { point: stop, className: MAIN_PIN, mark: String(stop.seq) })
	);
	const backup = plan.backupFirstStop ?? undefined;
	if (backup === undefined) return main;
	return [...main, pin(map, { point: backup, className: BACKUP_PIN, mark: BACKUP_MARK })];
}

function fit(map: MapLibreMap, stops: readonly PlanStop[]): void {
	if (stops.length === 0) return;
	const bounds = new LngLatBounds();
	for (const stop of stops) bounds.extend([stop.lng, stop.lat]);
	map.fitBounds(bounds, { padding: FIT_PADDING, maxZoom: FIT_MAX_ZOOM, animate: false });
}

function baseMap(options: RouteMapOptions): MapLibreMap {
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
	return map;
}

export function createRouteMap(options: RouteMapOptions): RouteMapView {
	const map = baseMap(options);
	let plan: Plan | undefined;
	let markers: Marker[] = [];
	map.on('load', () => {
		addLayers(map, routeData(plan));
	});
	return {
		show(next) {
			plan = next;
			void map.getSource<GeoJSONSource>(SOURCE_ID)?.setData(routeData(next));
			for (const marker of markers) marker.remove();
			markers = pins(map, next);
			fit(map, mainStops(next));
		},
		focus(stop) {
			map.flyTo({ center: [stop.lng, stop.lat], zoom: FOCUS_ZOOM });
		},
		destroy() {
			map.remove();
		}
	};
}
