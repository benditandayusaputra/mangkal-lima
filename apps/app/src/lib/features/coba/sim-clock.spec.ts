import { describe, expect, it } from 'vitest';
import planExample from '../../../../../../docs/api/examples/me-plan.json' with { type: 'json' };
import type { Plan } from '#lib/features/pedagang/vendor-api.ts';
import { clockSteps, daySummary } from './sim-clock';

const plan = planExample.body as Plan;

function byTarget(steps: ReturnType<typeof clockSteps>) {
	return Object.fromEntries(steps.map((step) => [step.target, step]));
}

describe('clockSteps', () => {
	it('offers the morning message and the first move and stop end before 05.00', () => {
		const steps = byTarget(clockSteps(plan, '2026-11-25T04:30:00+07:00', false));
		expect(steps.MORNING).toEqual({ target: 'MORNING', at: '05.00', enabled: true });
		expect(steps.NEXT_MOVE).toEqual({ target: 'NEXT_MOVE', at: '08.15', enabled: true });
		expect(steps.STOP_END).toEqual({ target: 'STOP_END', at: '08.00', enabled: true });
	});

	it('moves on to the next targets as the clock advances', () => {
		const steps = byTarget(clockSteps(plan, '2026-11-25T08:15:00+07:00', false));
		expect(steps.MORNING?.enabled).toBe(false);
		expect(steps.NEXT_MOVE?.at).toBe('10.45');
		expect(steps.STOP_END?.at).toBe('10.30');
	});

	it('closes the day half an hour after the last stop ends', () => {
		const steps = byTarget(clockSteps(plan, '2026-11-25T17:00:00+07:00', false));
		expect(steps.NEXT_MOVE?.enabled).toBe(false);
		expect(steps.STOP_END).toEqual({ target: 'STOP_END', at: '17.30', enabled: true });
	});

	it('disables everything once the day is finished', () => {
		const steps = clockSteps(plan, '2026-11-25T17:00:00+07:00', true);
		expect(steps.every((step) => !step.enabled)).toBe(true);
	});

	it('keeps targets usable without a known plan', () => {
		const steps = byTarget(clockSteps(undefined, '2026-11-25T06:00:00+07:00', false));
		expect(steps.NEXT_MOVE).toEqual({ target: 'NEXT_MOVE', at: undefined, enabled: true });
		expect(steps.MORNING?.enabled).toBe(false);
	});
});

describe('daySummary', () => {
	it('counts reported main stops', () => {
		expect(daySummary(plan)).toEqual({ total: 5, reported: 1 });
	});
});
