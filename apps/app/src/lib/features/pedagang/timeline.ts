import type { Plan, PlanStop } from './vendor-api';

export type StopPhase = 'done' | 'now' | 'upcoming';

export interface TimedStop {
	readonly stop: PlanStop;
	readonly startsAt: number;
	readonly endsAt: number;
}

const JAKARTA_OFFSET = '+07:00';
const DAY_MS = 86_400_000;

function at(date: string, clock: string, dayOffset: number): number {
	return Date.parse(`${date}T${clock}:00${JAKARTA_OFFSET}`) + dayOffset * DAY_MS;
}

export function mainStops(plan: Plan): PlanStop[] {
	return plan.stops.filter((stop) => stop.route === 'MAIN').sort((a, b) => a.seq - b.seq);
}

export function backupStops(plan: Plan): PlanStop[] {
	return plan.stops.filter((stop) => stop.route === 'BACKUP').sort((a, b) => a.seq - b.seq);
}

export function timeStops(plan: Plan, stops: readonly PlanStop[] = mainStops(plan)): TimedStop[] {
	let dayOffset = 0;
	let previousStart = Number.NEGATIVE_INFINITY;
	return stops.map((stop) => {
		let startsAt = at(plan.date, stop.start, dayOffset);
		if (startsAt < previousStart) {
			dayOffset += 1;
			startsAt += DAY_MS;
		}
		previousStart = startsAt;
		let endsAt = at(plan.date, stop.end, dayOffset);
		if (endsAt <= startsAt) endsAt += DAY_MS;
		return { stop, startsAt, endsAt };
	});
}

export function phaseOf(timed: TimedStop, now: number): StopPhase {
	if (now >= timed.endsAt) return 'done';
	if (now >= timed.startsAt) return 'now';
	return 'upcoming';
}

export function focusStop(timed: readonly TimedStop[], now: number): TimedStop | undefined {
	return timed.find((item) => phaseOf(item, now) !== 'done');
}

export function nextAfter(timed: readonly TimedStop[], current: TimedStop): TimedStop | undefined {
	return timed[timed.indexOf(current) + 1];
}

export function stopToReport(
	timed: readonly TimedStop[],
	now: number,
	isReported: (stopId: string) => boolean
): TimedStop | undefined {
	return timed.filter((item) => phaseOf(item, now) === 'done' && !isReported(item.stop.id)).at(-1);
}

export function canReport(timed: TimedStop, now: number): boolean {
	return phaseOf(timed, now) !== 'upcoming';
}

export function doneCount(timed: readonly TimedStop[], now: number): number {
	return timed.filter((item) => phaseOf(item, now) === 'done').length;
}
