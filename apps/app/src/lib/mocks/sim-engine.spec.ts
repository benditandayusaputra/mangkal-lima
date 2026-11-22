import { describe, expect, it } from 'vitest';
import { createSimMock } from './sim-engine';

function started() {
	const sim = createSimMock();
	const view = sim.create('PAK_DARTO');
	return { sim, id: view.id, token: view.token, view };
}

describe('createSimMock', () => {
	it('starts before the morning message with a greeting', () => {
		const { view } = started();
		expect(view.simClock).toBe('2026-11-25T04:30:00+07:00');
		expect(view.messages[0]?.text).toContain('Pak Darto');
	});

	it('sends the morning template once with listen and day off buttons', () => {
		const { sim, id, token } = started();
		const morning = sim.advance(id, token, 'MORNING');
		expect(morning?.simClock).toBe('2026-11-25T05:00:00+07:00');
		expect(morning?.messages[0]?.kind).toBe('TEMPLATE');
		expect(morning?.messages[0]?.buttons.map((button) => button.id)).toEqual(['LISTEN', 'DAY_OFF']);
		expect(sim.advance(id, token, 'MORNING')?.messages).toEqual([]);
	});

	it('reminds 15 minutes before the next stop and asks for a report when a stop ends', () => {
		const { sim, id, token } = started();
		sim.advance(id, token, 'MORNING');
		expect(sim.advance(id, token, 'NEXT_MOVE')?.simClock).toBe('2026-11-25T08:15:00+07:00');
		const ended = sim.advance(id, token, 'STOP_END');
		expect(ended?.messages[0]?.text).toContain('bagaimana, Pak?');
	});

	it('asks why after a quiet report and records it on the plan', () => {
		const { sim, id, token } = started();
		sim.login(id, token);
		const stopId = sim.currentPlan()?.stops.find((stop) => stop.seq === 1)?.id ?? '';
		const reply = sim.input(id, token, { type: 'BUTTON', payload: `REPORT:${stopId}:-1` });
		expect(reply?.messages[1]?.buttons.map((button) => button.title)).toContain('Banyak saingan');
		expect(sim.currentPlan()?.stops.find((stop) => stop.id === stopId)?.reported).toBe('SEPI');
	});

	it('finishes the day after the last stop and on day off', () => {
		const { sim, id, token } = started();
		let finished = false;
		for (let step = 0; step < 10 && !finished; step += 1) {
			finished = sim.advance(id, token, 'STOP_END')?.dayFinished ?? false;
		}
		expect(finished).toBe(true);
		const other = sim.create('BU_NARTI');
		const dayOff = sim.input(other.id, other.token, { type: 'BUTTON', payload: 'DAY_OFF' });
		expect(dayOff?.dayFinished).toBe(true);
		expect(dayOff?.messages[0]?.text).toContain('Baik, Bu.');
	});

	it('rejects a wrong token', () => {
		const { sim, id } = started();
		expect(sim.advance(id, 'wrong', 'MORNING')).toBeUndefined();
		expect(sim.login(id, 'wrong')).toBeUndefined();
	});

	it('answers unknown text with help and a location with a visit question', () => {
		const { sim, id, token } = started();
		expect(sim.input(id, token, { type: 'TEXT', payload: 'halo' })?.messages[0]?.text).toContain(
			'Tekan salah satu tombol'
		);
		const location = sim.input(id, token, {
			type: 'LOCATION',
			location: { lat: -6.2, lng: 106.8 }
		});
		expect(location?.messages[0]?.buttons[0]?.id).toBe('VISIT_HERE');
	});
});
