import type { IconName } from '#lib/components/icons.ts';
import type { Tone } from '#lib/features/pedagang/tones.ts';
import type { ChatMessage } from './sim-api';

export type ChatEntry =
	| {
			readonly id: number;
			readonly kind: 'out';
			readonly at: string;
			readonly message: ChatMessage;
	  }
	| {
			readonly id: number;
			readonly kind: 'in';
			readonly at: string;
			readonly text: string;
			readonly icon: IconName;
	  }
	| { readonly id: number; readonly kind: 'clock'; readonly at: string };

type WithoutId<Entry> = Entry extends unknown ? Omit<Entry, 'id'> : never;

export type NewChatEntry = WithoutId<ChatEntry>;

export interface ButtonLook {
	readonly icon: IconName | undefined;
	readonly tone: Tone;
}

const REPORT_LOOK: Readonly<Record<string, ButtonLook>> = {
	'1': { icon: 'up', tone: 'success' },
	'0': { icon: 'flat', tone: 'info' },
	'-1': { icon: 'down', tone: 'danger' }
};

const COMMAND_LOOK: Readonly<Record<string, ButtonLook>> = {
	LISTEN: { icon: 'speaker', tone: 'neutral' },
	DAY_OFF: { icon: 'calendarOff', tone: 'neutral' },
	SOLD_OUT: { icon: 'store', tone: 'neutral' },
	VISIT_HERE: { icon: 'pin', tone: 'neutral' }
};

const PLAIN: ButtonLook = { icon: undefined, tone: 'neutral' };

export function buttonLook(buttonId: string): ButtonLook {
	if (buttonId.startsWith('REPORT:')) {
		return REPORT_LOOK[buttonId.slice(buttonId.lastIndexOf(':') + 1)] ?? PLAIN;
	}
	return COMMAND_LOOK[buttonId] ?? PLAIN;
}

export function mapsUrl(lat: number, lng: number): string {
	return `https://www.google.com/maps/search/?api=1&query=${String(lat)},${String(lng)}`;
}
