import type { MessageKey } from '#lib/i18n/messages.ts';
import type { GeoPoint, SimPersona } from './sim-api';

export interface PersonaInfo {
	readonly id: SimPersona;
	readonly name: MessageKey;
	readonly detail: MessageKey;
	readonly avatar: string;
	readonly home: GeoPoint;
}

const PAK_DARTO: PersonaInfo = {
	id: 'PAK_DARTO',
	name: 'coba.persona.PAK_DARTO',
	detail: 'coba.persona.PAK_DARTO.detail',
	avatar: '/ilustrasi/persona-darto.svg',
	home: { lat: -6.2297, lng: 106.8516 }
};

export const PERSONAS: readonly PersonaInfo[] = [
	PAK_DARTO,
	{
		id: 'BU_NARTI',
		name: 'coba.persona.BU_NARTI',
		detail: 'coba.persona.BU_NARTI.detail',
		avatar: '/ilustrasi/persona-narti.svg',
		home: { lat: -6.235, lng: 106.856 }
	},
	{
		id: 'MAS_RIAN',
		name: 'coba.persona.MAS_RIAN',
		detail: 'coba.persona.MAS_RIAN.detail',
		avatar: '/ilustrasi/persona-rian.svg',
		home: { lat: -6.2425, lng: 106.799 }
	}
];

export function personaInfo(id: SimPersona): PersonaInfo {
	return PERSONAS.find((persona) => persona.id === id) ?? PAK_DARTO;
}
