import 'maplibre-gl/dist/maplibre-gl.css';
import {
	AttributionControl,
	Map as MapLibreMap,
	NavigationControl,
	setWorkerUrl
} from 'maplibre-gl';
import workerUrl from 'maplibre-gl/dist/maplibre-gl-worker.mjs?url';
import type { GeoPoint } from '#lib/features/pedagang/vendor-api.ts';

setWorkerUrl(workerUrl);

const HOME_ZOOM = 16;

export interface HomeMapOptions {
	readonly container: HTMLElement;
	readonly styleUrl: string;
	readonly bounds: readonly [number, number, number, number];
	readonly attributions: readonly string[];
	readonly onpick: (point: GeoPoint) => void;
}

export interface HomeMapView {
	show(point: GeoPoint): void;
	destroy(): void;
}

export function createHomeMap(options: HomeMapOptions): HomeMapView {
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
	map.on('moveend', (event) => {
		if (!('originalEvent' in event) || event.originalEvent === undefined) return;
		const { lat, lng } = map.getCenter();
		options.onpick({ lat, lng });
	});
	return {
		show(point) {
			map.jumpTo({ center: [point.lng, point.lat], zoom: HOME_ZOOM });
		},
		destroy() {
			map.remove();
		}
	};
}
