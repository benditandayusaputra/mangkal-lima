import { debounce } from '#lib/util/debounce.ts';
import { initialFilter } from './defaults';
import {
	fetchCell,
	fetchHeat,
	fetchMeta,
	type CellExplanation,
	type DayType,
	type HeatCell,
	type HeatFilter,
	type MapMeta,
	type ProductType
} from './map-api';

export type LoadStatus = 'idle' | 'loading' | 'ready' | 'error';

const HOUR_DEBOUNCE_MS = 150;
const DEFAULT_PRODUCT: ProductType = 'KOPI';

export class PetaState {
	meta = $state<MapMeta | undefined>();
	metaStatus = $state<LoadStatus>('loading');
	filter = $state<HeatFilter>(initialFilter());
	cells = $state<readonly HeatCell[]>([]);
	heatStatus = $state<LoadStatus>('idle');
	selectedCell = $state<string | undefined>();
	explanation = $state<CellExplanation | undefined>();
	explanationStatus = $state<LoadStatus>('idle');

	#heatRequest = 0;
	#cellRequest = 0;
	readonly #loadHeatLater = debounce(() => void this.loadHeat(), HOUR_DEBOUNCE_MS);

	async init(): Promise<void> {
		this.metaStatus = 'loading';
		const heat = this.loadHeat();
		try {
			const meta = await fetchMeta();
			this.meta = meta;
			this.metaStatus = 'ready';
			if (!meta.products.includes(this.filter.product)) {
				this.filter = { ...this.filter, product: meta.products[0] ?? DEFAULT_PRODUCT };
				await this.loadHeat();
			}
		} catch {
			this.metaStatus = 'error';
		}
		await heat;
	}

	setProduct(product: ProductType): void {
		this.filter = { ...this.filter, product };
		void this.loadHeat();
	}

	setDayType(dayType: DayType): void {
		this.filter = { ...this.filter, dayType };
		void this.loadHeat();
	}

	setHour(hour: number): void {
		this.filter = { ...this.filter, hour };
		this.#loadHeatLater();
	}

	async loadHeat(): Promise<void> {
		const request = ++this.#heatRequest;
		this.heatStatus = 'loading';
		try {
			const cells = await fetchHeat(this.filter);
			if (request !== this.#heatRequest) return;
			this.cells = cells;
			this.heatStatus = 'ready';
			if (this.selectedCell !== undefined) await this.selectCell(this.selectedCell);
		} catch {
			if (request === this.#heatRequest) this.heatStatus = 'error';
		}
	}

	async selectCell(cell: string): Promise<void> {
		const request = ++this.#cellRequest;
		this.selectedCell = cell;
		this.explanationStatus = 'loading';
		try {
			const explanation = await fetchCell(cell, this.filter);
			if (request !== this.#cellRequest) return;
			this.explanation = explanation;
			this.explanationStatus = 'ready';
		} catch {
			if (request === this.#cellRequest) this.explanationStatus = 'error';
		}
	}

	clearSelection(): void {
		this.#cellRequest++;
		this.selectedCell = undefined;
		this.explanation = undefined;
		this.explanationStatus = 'idle';
	}
}
