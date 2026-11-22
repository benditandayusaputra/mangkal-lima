import type { Action } from 'svelte/action';

export const reveal: Action<HTMLElement, number | undefined> = (node, delay = 0) => {
	if (matchMedia('(prefers-reduced-motion: reduce)').matches) return;
	node.dataset.reveal = 'hidden';
	node.style.transitionDelay = `${String(delay)}ms`;
	const observer = new IntersectionObserver(
		(entries) => {
			if (!entries.some((entry) => entry.isIntersecting)) return;
			node.dataset.reveal = 'shown';
			observer.disconnect();
		},
		{ rootMargin: '0px 0px -8% 0px' }
	);
	observer.observe(node);
	return {
		destroy: () => {
			observer.disconnect();
		}
	};
};
