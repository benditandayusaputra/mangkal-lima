export function focusPageHeading(root: ParentNode): void {
	const heading = root.querySelector('h1');
	if (heading === null) return;
	heading.setAttribute('tabindex', '-1');
	heading.focus();
}
