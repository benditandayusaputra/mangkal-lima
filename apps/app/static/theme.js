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
})();
