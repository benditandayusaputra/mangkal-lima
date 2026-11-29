const LEADING_POSITION =
	/^(depan|ujung|dekat|seberang|samping|belakang|pojok|sebelah|pinggir)\s+(.+)$/i;
const TRAILING_RELATION = /^(.+?)\s+(dekat|belakang|depan|samping|seberang|sebelah)\s+(.+)$/i;

export interface StopName {
	readonly place: string;
	readonly whereabouts: readonly string[];
}

function capitalize(text: string): string {
	return text.charAt(0).toUpperCase() + text.slice(1);
}

export function splitStopLabel(label: string): StopName {
	const trimmed = label.trim();
	const leading = LEADING_POSITION.exec(trimmed);
	const rest = leading?.[2] ?? trimmed;
	const relation = TRAILING_RELATION.exec(rest);
	const place = relation?.[1] ?? rest;
	const whereabouts = [
		...(leading?.[1] ? [`${leading[1].toLowerCase()} ${place}`] : []),
		...(relation?.[2] && relation[3] ? [`${relation[2].toLowerCase()} ${relation[3]}`] : [])
	];
	return { place: capitalize(place), whereabouts };
}
