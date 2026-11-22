(() => {
	let theme = 'light';
	try {
		const saved = localStorage.getItem('mangkal-theme');
		theme =
			saved === 'light' || saved === 'dark'
				? saved
				: matchMedia('(prefers-color-scheme: dark)').matches
					? 'dark'
					: 'light';
	} catch {
		theme = 'light';
	}
	document.documentElement.dataset.theme = theme;

	if (/^\/p(\/|$)/.test(location.pathname)) {
		for (const href of ['/api/v1/auth/me', '/api/v1/me/plan']) {
			const link = document.createElement('link');
			link.rel = 'preload';
			link.as = 'fetch';
			link.href = href;
			link.crossOrigin = 'anonymous';
			document.head.append(link);
		}
	}
})();
