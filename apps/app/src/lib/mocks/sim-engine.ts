import planExample from '../../../../../docs/api/examples/me-plan.json' with { type: 'json' };
import type {
	ChatButton,
	ChatMessage,
	SimClockTarget,
	SimInput,
	SimPersona,
	SimSessionView,
	SimTurn
} from '#lib/features/coba/sim-api.ts';
import type { SessionUser } from '#lib/auth/auth-api.ts';
import type { Plan, PlanStop } from '#lib/features/pedagang/vendor-api.ts';
import { EXAMPLE_ANCHOR_DATE } from './routes';

const TEMPLATE_PLAN = planExample.body as Plan;
const MINUTES_PER_HOUR = 60;
const START_CLOCK = '04:30';
const MORNING_CLOCK = '05:00';
const EXPIRES_CLOCK = '06:30';
const REMINDER_LEAD_MINUTES = 15;
const DEMO_AUDIO_MS = 34_000;
const ID_DIGITS = 12;
const CLOCK_DIGITS = 2;

const CALLS: Readonly<Record<SimPersona, { readonly name: string; readonly call: string }>> = {
	PAK_DARTO: { name: 'Pak Darto', call: 'Pak' },
	BU_NARTI: { name: 'Bu Narti', call: 'Bu' },
	MAS_RIAN: { name: 'Mas Rian', call: 'Mas' }
};

interface MockSession {
	readonly id: string;
	readonly token: string;
	readonly persona: SimPersona;
	readonly plan: Plan;
	minutes: number;
	morningSent: boolean;
	dayFinished: boolean;
	reports: number;
}

function minutesOf(clock: string): number {
	const [hours = '0', minutes = '0'] = clock.split(':');
	return Number(hours) * MINUTES_PER_HOUR + Number(minutes);
}

function clockOf(total: number): string {
	const pad = (value: number) => String(value).padStart(CLOCK_DIGITS, '0');
	return `${pad(Math.floor(total / MINUTES_PER_HOUR))}:${pad(total % MINUTES_PER_HOUR)}`;
}

function isoAt(total: number): string {
	return `${EXAMPLE_ANCHOR_DATE}T${clockOf(total)}:00+07:00`;
}

function spoken(clock: string): string {
	return clock.replace(':', '.');
}

function message(kind: ChatMessage['kind'], extra: Partial<ChatMessage> = {}): ChatMessage {
	return { kind, buttons: [], ...extra };
}

const button = (id: string, title: string): ChatButton => ({ id, title });
const text = (body: string) => message('TEXT', { text: body });
const choices = (body: string, buttons: ChatButton[]) =>
	message('BUTTONS', { text: body, buttons });

function template(body: string, stop: PlanStop, buttons: ChatButton[]): ChatMessage {
	return message('TEMPLATE', {
		text: body,
		buttons,
		location: { lat: stop.lat, lng: stop.lng },
		label: stop.label
	});
}

function mainStops(plan: Plan): PlanStop[] {
	return plan.stops.filter((stop) => stop.route === 'MAIN').sort((a, b) => a.seq - b.seq);
}

function freshPlan(): Plan {
	const plan = structuredClone(TEMPLATE_PLAN);
	return {
		...plan,
		stops: plan.stops.map((stop) => ({ ...stop, reported: undefined, reportId: undefined }))
	};
}

function morning(session: MockSession): ChatMessage[] {
	const [first] = mainStops(session.plan);
	if (session.morningSent || first === undefined) return [];
	session.morningSent = true;
	session.minutes = Math.max(session.minutes, minutesOf(MORNING_CLOCK));
	const { name } = CALLS[session.persona];
	const count = mainStops(session.plan).length;
	return [
		template(
			`Selamat pagi, ${name}. Hari ini mulai di ${first.label}, jam ${spoken(first.start)} sampai ${spoken(first.end)}. Ada ${String(count)} titik hari ini.`,
			first,
			[button('LISTEN', 'Dengarkan'), button('DAY_OFF', 'Libur hari ini')]
		)
	];
}

function nextMove(session: MockSession): ChatMessage[] {
	const next = mainStops(session.plan)
		.slice(1)
		.find((stop) => minutesOf(stop.start) - REMINDER_LEAD_MINUTES > session.minutes);
	if (next === undefined) return [];
	session.minutes = minutesOf(next.start) - REMINDER_LEAD_MINUTES;
	return [
		template(
			`${CALLS[session.persona].name}, sebentar lagi pindah ke ${next.label}. Mulai jam ${spoken(next.start)}.`,
			next,
			[button('LISTEN', 'Dengarkan'), button('SOLD_OUT', 'Habis')]
		)
	];
}

function stopEnd(session: MockSession): ChatMessage[] {
	const stops = mainStops(session.plan);
	const index = stops.findIndex((stop) => minutesOf(stop.end) > session.minutes);
	const stop = stops[index];
	if (stop === undefined) {
		session.dayFinished = true;
		return [];
	}
	session.minutes = minutesOf(stop.end);
	session.dayFinished = index === stops.length - 1;
	return [
		choices(`Tadi di ${stop.label} bagaimana, ${CALLS[session.persona].call}?`, [
			button(`REPORT:${stop.id}:1`, 'Ramai'),
			button(`REPORT:${stop.id}:0`, 'Biasa'),
			button(`REPORT:${stop.id}:-1`, 'Sepi')
		])
	];
}

const REPORT_VALUES: Readonly<Record<string, PlanStop['reported']>> = {
	'1': 'RAMAI',
	'0': 'BIASA',
	'-1': 'SEPI'
};

function report(session: MockSession, payload: string): ChatMessage[] {
	const [, stopId = '', value = ''] = payload.split(':');
	const reportId = `sim-report-${String(++session.reports)}`;
	const stop = session.plan.stops.find((candidate) => candidate.id === stopId);
	if (stop !== undefined) Object.assign(stop, { reported: REPORT_VALUES[value], reportId });
	const call = CALLS[session.persona].call;
	const thanks = text(`Terima kasih, ${call}. Laporan ini membantu pedagang lain juga.`);
	if (value !== '-1') return [thanks];
	return [
		thanks,
		choices('Kenapa sepi?', [
			button(`REASON:${reportId}:SEPI_ORANG`, 'Orangnya sedikit'),
			button(`REASON:${reportId}:BANYAK_SAINGAN`, 'Banyak saingan'),
			button(`REASON:${reportId}:MORE`, 'Alasan lain')
		])
	];
}

function reason(session: MockSession, payload: string): ChatMessage[] {
	const [, reportId = '', code = ''] = payload.split(':');
	if (code !== 'MORE') {
		return [text(`Terima kasih, ${CALLS[session.persona].call}. Alasannya sudah dicatat.`)];
	}
	return [
		choices('Alasan lainnya:', [
			button(`REASON:${reportId}:HUJAN`, 'Hujan'),
			button(`REASON:${reportId}:DILARANG_ATAU_PUNGUTAN`, 'Disuruh pindah'),
			button(`REASON:${reportId}:TIDAK_SAMPAI`, 'Tidak jadi ke sana')
		])
	];
}

function help(session: MockSession): ChatMessage[] {
	const call = CALLS[session.persona].call;
	return [choices(`Maaf, ${call}. Tekan salah satu tombol ya.`, [button('LISTEN', 'Dengarkan')])];
}

function closeDay(session: MockSession, reply: string): ChatMessage[] {
	session.dayFinished = true;
	return [text(reply)];
}

function pressed(session: MockSession, payload: string): ChatMessage[] {
	const call = CALLS[session.persona].call;
	if (payload === 'LISTEN') {
		return [
			message('AUDIO', { url: '/media/demo/jadwal.ogg', durationMs: DEMO_AUDIO_MS }),
			text('Kalau mau dengar lagi, tekan Dengarkan.')
		];
	}
	if (payload === 'DAY_OFF') {
		return closeDay(session, `Baik, ${call}. Hari ini tidak ada jadwal. Sampai besok.`);
	}
	if (payload === 'SOLD_OUT') {
		return closeDay(session, `Alhamdulillah, ${call}. Sisa jadwal hari ini dibatalkan.`);
	}
	if (payload === 'VISIT_HERE') return [text(`Terima kasih, ${call}. Sudah dicatat.`)];
	if (payload.startsWith('REPORT:')) return report(session, payload);
	if (payload.startsWith('REASON:')) return reason(session, payload);
	return help(session);
}

function replyTo(session: MockSession, input: SimInput): ChatMessage[] {
	if (input.type === 'BUTTON') return pressed(session, input.payload ?? '');
	if (input.type === 'LOCATION') {
		return [choices('Jualan di sini?', [button('VISIT_HERE', 'Saya jualan di sini')])];
	}
	return help(session);
}

const ADVANCE: Readonly<Record<SimClockTarget, (session: MockSession) => ChatMessage[]>> = {
	MORNING: morning,
	NEXT_MOVE: nextMove,
	STOP_END: stopEnd
};

function turn(session: MockSession, messages: ChatMessage[]): SimTurn {
	return { simClock: isoAt(session.minutes), messages, dayFinished: session.dayFinished };
}

export interface SimMock {
	create(persona: SimPersona): SimSessionView;
	input(id: string, token: string, input: SimInput): SimTurn | undefined;
	advance(id: string, token: string, target: SimClockTarget): SimTurn | undefined;
	login(id: string, token: string): SessionUser | undefined;
	currentPlan(): Plan | undefined;
}

function openSession(persona: SimPersona, serial: number): MockSession {
	return {
		id: `01936b2e-5a00-7000-8000-${String(serial).padStart(ID_DIGITS, '0')}`,
		token: `sim-token-${String(serial)}`,
		persona,
		plan: freshPlan(),
		minutes: minutesOf(START_CLOCK),
		morningSent: false,
		dayFinished: false,
		reports: 0
	};
}

function sessionView(session: MockSession): SimSessionView {
	const { name } = CALLS[session.persona];
	return {
		id: session.id,
		token: session.token,
		persona: session.persona,
		simClock: isoAt(session.minutes),
		expiresAt: isoAt(minutesOf(EXPIRES_CLOCK)),
		messages: [text(`Halo, ${name}. Jadwal hari ini sudah dibuat dan dikirim jam 05.00.`)]
	};
}

function vendorUser(session: MockSession): SessionUser {
	return {
		id: session.id,
		role: 'VENDOR',
		displayName: CALLS[session.persona].name,
		hasPasskey: false,
		passkeyRequired: false
	};
}

export function createSimMock(): SimMock {
	const sessions = new Map<string, MockSession>();
	let created = 0;
	let signedIn: MockSession | undefined;
	const find = (id: string, token: string): MockSession | undefined => {
		const session = sessions.get(id);
		return session?.token === token ? session : undefined;
	};
	return {
		create(persona) {
			created += 1;
			const session = openSession(persona, created);
			sessions.set(session.id, session);
			return sessionView(session);
		},
		input(id, token, input) {
			const session = find(id, token);
			return session === undefined ? undefined : turn(session, replyTo(session, input));
		},
		advance(id, token, target) {
			const session = find(id, token);
			return session === undefined ? undefined : turn(session, ADVANCE[target](session));
		},
		login(id, token) {
			signedIn = find(id, token);
			return signedIn === undefined ? undefined : vendorUser(signedIn);
		},
		currentPlan: () => signedIn?.plan
	};
}
