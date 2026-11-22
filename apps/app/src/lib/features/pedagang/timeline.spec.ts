import { describe, expect, it } from 'vitest';
import {
	backupStops,
	doneCount,
	focusStop,
	phaseOf,
	stopToReport,
	timeStops,
	type TimedStop
} from './timeline';
import type { Plan, PlanStop } from './vendor-api';

function stop(id: string, seq: number, start: string, end: string): PlanStop {
	return {
		id,
		seq,
		route: 'MAIN',
		label: id,
		lat: 0,
		lng: 0,
		start,
		end,
		reasons: [],
		confidence: 'PERKIRAAN',
		isTrial: false,
		mapsUrl: ''
	};
}

function backup(id: string, seq: number): PlanStop {
	return { ...stop(id, seq, '06:00', '08:00'), route: 'BACKUP' };
}

function plan(stops: PlanStop[]): Plan {
	return {
		planId: 'p',
		date: '2026-11-25',
		version: 1,
		status: 'ACTIVE',
		audioAvailable: false,
		stops
	};
}

const jakarta = (time: string, date = '2026-11-25') => Date.parse(`${date}T${time}:00+07:00`);

const day = timeStops(
	plan([stop('b', 2, '08:30', '10:30'), stop('a', 1, '06:00', '08:00'), backup('x', 1)])
);

describe('timeStops', () => {
	it('orders main stops and anchors them in Jakarta time', () => {
		expect(day.map((item) => item.stop.id)).toEqual(['a', 'b']);
		expect(day[0]?.startsAt).toBe(jakarta('06:00'));
	});

	it('EC_03 moves stops after midnight to the next day', () => {
		const night = timeStops(plan([stop('a', 1, '18:00', '23:30'), stop('b', 2, '00:30', '02:00')]));
		expect(night[1]?.startsAt).toBe(jakarta('00:30', '2026-11-26'));
		expect(night[1]?.endsAt).toBe(jakarta('02:00', '2026-11-26'));
	});

	it('EC_03 lets a single stop cross midnight', () => {
		const [late] = timeStops(plan([stop('a', 1, '22:00', '01:00')]));
		expect(late?.endsAt).toBe(jakarta('01:00', '2026-11-26'));
	});
});

describe('phases', () => {
	const first = day[0] as TimedStop;

	it('reads upcoming, now and done', () => {
		expect(phaseOf(first, jakarta('05:59'))).toBe('upcoming');
		expect(phaseOf(first, jakarta('06:00'))).toBe('now');
		expect(phaseOf(first, jakarta('08:00'))).toBe('done');
	});

	it('focuses the running stop, then the next one, then nothing', () => {
		expect(focusStop(day, jakarta('07:00'))?.stop.id).toBe('a');
		expect(focusStop(day, jakarta('08:10'))?.stop.id).toBe('b');
		expect(focusStop(day, jakarta('11:00'))).toBeUndefined();
	});

	it('asks to report the latest finished stop that has no report', () => {
		const reported = new Set(['a']);
		expect(stopToReport(day, jakarta('11:00'), (id) => reported.has(id))?.stop.id).toBe('b');
		expect(stopToReport(day, jakarta('09:00'), (id) => reported.has(id))).toBeUndefined();
	});

	it('counts finished stops', () => {
		expect(doneCount(day, jakarta('09:00'))).toBe(1);
	});

	it('keeps backup stops separate', () => {
		const withBackup = plan([stop('a', 1, '06:00', '08:00'), backup('x', 1)]);
		expect(backupStops(withBackup).map((item) => item.id)).toEqual(['x']);
	});
});
