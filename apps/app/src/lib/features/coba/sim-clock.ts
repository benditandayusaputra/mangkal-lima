import { jakartaClock } from '#lib/features/pedagang/format.ts';
import { mainStops, timeStops, type TimedStop } from '#lib/features/pedagang/timeline.ts';
import type { Plan } from '#lib/features/pedagang/vendor-api.ts';
import type { SimClockTarget } from './sim-api';

const MORNING_LABEL = '05.00';
const REMINDER_LEAD_MS = 900_000;
const DAY_CLOSE_MS = 1_800_000;

export interface ClockStep {
	readonly target: SimClockTarget;
	readonly at: string | undefined;
	readonly enabled: boolean;
}

export interface DaySummary {
	readonly total: number;
	readonly reported: number;
}

function firstAfter(times: readonly number[], now: number): number | undefined {
	return times.find((time) => time > now);
}

function step(target: SimClockTarget, at: number | undefined, enabled: boolean): ClockStep {
	return { target, at: at === undefined ? undefined : jakartaClock(at), enabled };
}

function nextStopEnd(stops: readonly TimedStop[], now: number): number | undefined {
	const lastEnd = stops.at(-1)?.endsAt;
	const dayClose = lastEnd === undefined ? undefined : lastEnd + DAY_CLOSE_MS;
	return (
		firstAfter(
			stops.map((stop) => stop.endsAt),
			now
		) ?? dayClose
	);
}

export function clockSteps(
	plan: Plan | undefined,
	simClock: string | undefined,
	dayFinished: boolean
): ClockStep[] {
	const now = simClock === undefined ? Number.NEGATIVE_INFINITY : Date.parse(simClock);
	const stops = plan === undefined ? [] : timeStops(plan);
	const nextMove = firstAfter(
		stops.slice(1).map((stop) => stop.startsAt - REMINDER_LEAD_MS),
		now
	);
	const stopEnd = nextStopEnd(stops, now);
	const open = !dayFinished;
	const unknown = plan === undefined;
	const beforeMorning = simClock === undefined || jakartaClock(now) < MORNING_LABEL;
	return [
		{ target: 'MORNING', at: MORNING_LABEL, enabled: open && beforeMorning },
		step('NEXT_MOVE', nextMove, open && (unknown || nextMove !== undefined)),
		step('STOP_END', stopEnd, open && (unknown || stopEnd !== undefined))
	];
}

export function daySummary(plan: Plan): DaySummary {
	const stops = mainStops(plan);
	return { total: stops.length, reported: stops.filter((stop) => stop.reported).length };
}
