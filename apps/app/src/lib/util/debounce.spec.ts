import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { debounce } from './debounce';

describe('debounce', () => {
	beforeEach(() => {
		vi.useFakeTimers();
	});

	afterEach(() => {
		vi.useRealTimers();
	});

	it('runs once with the last arguments after the wait', () => {
		const run = vi.fn();
		const debounced = debounce(run, 150);

		debounced(7);
		debounced(8);
		vi.advanceTimersByTime(149);
		expect(run).not.toHaveBeenCalled();

		vi.advanceTimersByTime(1);
		expect(run).toHaveBeenCalledExactlyOnceWith(8);
	});
});
