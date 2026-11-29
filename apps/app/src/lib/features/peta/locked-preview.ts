const HEAT_CLASSES = [
	'bg-heat-1',
	'bg-heat-2',
	'bg-heat-3',
	'bg-heat-4',
	'bg-heat-5',
	'bg-heat-6'
] as const;
const COLUMNS = 12;
const ROWS = 9;
const SEED_STEP = 7;
const WAVE = 0.55;
const SPREAD = 2;

export function previewCells(): string[] {
	return Array.from({ length: COLUMNS * ROWS }, (_, index) => {
		const column = index % COLUMNS;
		const row = Math.floor(index / COLUMNS);
		const wave =
			Math.sin(column * WAVE) +
			Math.cos(row * WAVE) +
			((index * SEED_STEP) % HEAT_CLASSES.length) / HEAT_CLASSES.length;
		const level = Math.abs(Math.round(wave * SPREAD)) % HEAT_CLASSES.length;
		return HEAT_CLASSES[level] ?? 'bg-heat-1';
	});
}
