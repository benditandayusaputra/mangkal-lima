import { getContext, setContext } from 'svelte';
import type { IconName } from '#lib/components/icons.ts';
import { ApiError } from '#lib/api/errors.ts';
import { fetchPlan, type Plan } from '#lib/features/pedagang/vendor-api.ts';
import type { ChatEntry, NewChatEntry } from './chat';
import {
	advanceSimClock,
	createSimSession,
	loginAsSimVendor,
	sendSimInput,
	type ChatButton,
	type ChatMessage,
	type GeoPoint,
	type SimClockTarget,
	type SimCredentials,
	type SimInput,
	type SimPersona,
	type SimTurn
} from './sim-api';

export type SimStatus = 'idle' | 'starting' | 'ready' | 'limited' | 'error';

const CONTEXT_KEY = Symbol('sim-session');
const ISO_DATE_LENGTH = 10;

export class SimSession {
	status = $state<SimStatus>('idle');
	persona = $state<SimPersona>();
	clock = $state<string>();
	entries = $state<ChatEntry[]>([]);
	dayFinished = $state(false);
	busy = $state(false);
	failed = $state(false);
	plan = $state<Plan>();

	#credentials: SimCredentials | undefined;
	#signedIn = false;
	#nextId = 0;

	async start(persona: SimPersona): Promise<void> {
		this.#reset(persona);
		try {
			const view = await createSimSession(persona);
			this.#credentials = { id: view.id, token: view.token };
			this.clock = view.simClock;
			this.#receive(view.messages, view.simClock);
			this.status = 'ready';
			await this.#refreshPlan();
		} catch (error) {
			this.status =
				error instanceof ApiError && error.code === 'RATE_LIMITED' ? 'limited' : 'error';
		}
	}

	press(button: ChatButton): Promise<void> {
		return this.#send({ type: 'BUTTON', payload: button.id }, button.title, 'chat');
	}

	sendText(text: string): Promise<void> {
		return this.#send({ type: 'TEXT', payload: text }, text, 'chat');
	}

	shareLocation(location: GeoPoint, label: string): Promise<void> {
		return this.#send({ type: 'LOCATION', location }, label, 'pin');
	}

	sendVoiceSample(label: string): Promise<void> {
		return this.#send({ type: 'VOICE_SAMPLE' }, label, 'speaker');
	}

	async advance(target: SimClockTarget): Promise<void> {
		const turn = await this.#run((credentials) => advanceSimClock(credentials, target));
		if (turn === undefined) return;
		if (turn.simClock !== this.clock) this.#push({ kind: 'clock', at: turn.simClock });
		this.#apply(turn);
	}

	async openVendorMode(): Promise<boolean> {
		try {
			await this.#signIn();
			return this.#signedIn;
		} catch {
			this.failed = true;
			return false;
		}
	}

	async #send(input: SimInput, text: string, icon: IconName): Promise<void> {
		if (this.#credentials === undefined || this.busy) return;
		this.#push({ kind: 'in', at: this.clock ?? '', text, icon });
		const turn = await this.#run((credentials) => sendSimInput(credentials, input));
		if (turn !== undefined) this.#apply(turn);
	}

	async #run(
		call: (credentials: SimCredentials) => Promise<SimTurn>
	): Promise<SimTurn | undefined> {
		const credentials = this.#credentials;
		if (credentials === undefined || this.busy) return undefined;
		this.busy = true;
		this.failed = false;
		try {
			const turn = await call(credentials);
			return credentials === this.#credentials ? turn : undefined;
		} catch {
			this.failed = true;
			return undefined;
		} finally {
			this.busy = false;
		}
	}

	#apply(turn: SimTurn): void {
		this.clock = turn.simClock;
		this.#receive(turn.messages, turn.simClock);
		this.dayFinished = turn.dayFinished;
		void this.#refreshPlan();
	}

	#receive(messages: readonly ChatMessage[], at: string): void {
		for (const message of messages) this.#push({ kind: 'out', at, message });
	}

	#push(entry: NewChatEntry): void {
		this.entries.push({ ...entry, id: this.#nextId++ });
	}

	async #refreshPlan(): Promise<void> {
		const credentials = this.#credentials;
		const day = this.clock?.slice(0, ISO_DATE_LENGTH);
		try {
			await this.#signIn();
			const plan = await fetchPlan(day);
			if (credentials === this.#credentials) this.plan = plan;
		} catch {
			return;
		}
	}

	async #signIn(): Promise<void> {
		const credentials = this.#credentials;
		if (this.#signedIn || credentials === undefined) return;
		await loginAsSimVendor(credentials);
		this.#signedIn = credentials === this.#credentials;
	}

	#reset(persona: SimPersona): void {
		this.status = 'starting';
		this.persona = persona;
		this.clock = undefined;
		this.entries = [];
		this.dayFinished = false;
		this.busy = false;
		this.failed = false;
		this.plan = undefined;
		this.#credentials = undefined;
		this.#signedIn = false;
	}
}

export function provideSimSession(): SimSession {
	return setContext(CONTEXT_KEY, new SimSession());
}

export function useSimSession(): SimSession {
	return getContext<SimSession>(CONTEXT_KEY);
}
