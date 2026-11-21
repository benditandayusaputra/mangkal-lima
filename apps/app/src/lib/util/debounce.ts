export function debounce<Args extends unknown[]>(
	run: (...args: Args) => void,
	waitMs: number
): (...args: Args) => void {
	let timer: ReturnType<typeof setTimeout> | undefined;
	return (...args) => {
		clearTimeout(timer);
		timer = setTimeout(() => {
			run(...args);
		}, waitMs);
	};
}
