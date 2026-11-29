import type { Page, PageQuery } from './admin-api';

export type PagedLoad = 'loading' | 'ready' | 'error';

export const PAGE_SIZE = 20;

export class PagedList<Item> {
	items = $state<Item[]>([]);
	total = $state(0);
	page = $state(0);
	load = $state<PagedLoad>('loading');
	readonly #fetch: (query: PageQuery) => Promise<Page<Item>>;
	readonly #size: number;

	constructor(fetch: (query: PageQuery) => Promise<Page<Item>>, size = PAGE_SIZE) {
		this.#fetch = fetch;
		this.#size = size;
	}

	get pages(): number {
		return Math.max(1, Math.ceil(this.total / this.#size));
	}

	async goto(page: number): Promise<void> {
		this.page = Math.min(Math.max(page, 0), this.pages - 1);
		await this.refresh();
	}

	async refresh(quiet = false): Promise<void> {
		if (!quiet || this.items.length === 0) this.load = 'loading';
		try {
			const result = await this.#fetch({ page: this.page, size: this.#size });
			this.items = result.items;
			this.total = result.total;
			this.load = 'ready';
		} catch {
			this.load = 'error';
		}
	}
}
