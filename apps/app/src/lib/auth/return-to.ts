const PARAM = 'next';
const RETURN_ROUTES = { '/peta': '/(public)/peta' } as const;

export type ReturnRoute = (typeof RETURN_ROUTES)[keyof typeof RETURN_ROUTES];

export function returnTo(url: {
	readonly searchParams: { get(name: string): string | null };
}): ReturnRoute | undefined {
	const next = url.searchParams.get(PARAM);
	return next !== null && Object.hasOwn(RETURN_ROUTES, next)
		? RETURN_ROUTES[next as keyof typeof RETURN_ROUTES]
		: undefined;
}

export const RETURN_QUERY = { peta: withReturn('', '/peta').slice(1) } as const;

export function withReturn(signInHref: string, next: keyof typeof RETURN_ROUTES): string {
	return `${signInHref}?${new URLSearchParams({ [PARAM]: next }).toString()}`;
}
