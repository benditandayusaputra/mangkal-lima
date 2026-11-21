export const ICON_PATHS = {
	pin: [
		'M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21z',
		'M12 7.5a2 2 0 1 0 0 4 2 2 0 0 0 0-4z'
	],
	chat: [
		'M20.5 11.5a8.5 8.5 0 0 1-12.4 7.6l-4.6 1.4 1.4-4.4a8.5 8.5 0 1 1 15.6-4.6z',
		'M8.5 10.5h7M8.5 13.5h4'
	],
	map: ['M9 4 3.5 6v14L9 18l6 2 5.5-2V4L15 6 9 4z', 'M9 4v14M15 6v14'],
	check: ['M5 12.5l4.5 4.5L19 7.5'],
	ban: ['M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z', 'M5.6 5.6l12.8 12.8'],
	shield: ['M12 3l8 3v6c0 4.8-3.4 8-8 9-4.6-1-8-4.2-8-9V6l8-3z', 'M8.5 12l2.5 2.5 4.5-5'],
	up: ['M4 16l5-5 4 4 7-7', 'M15 8h5v5'],
	flat: ['M5 12h14'],
	down: ['M4 8l5 5 4-4 7 7', 'M15 16h5v-5'],
	close: ['M6 6l12 12M18 6 6 18']
} as const satisfies Record<string, readonly string[]>;

export type IconName = keyof typeof ICON_PATHS;
