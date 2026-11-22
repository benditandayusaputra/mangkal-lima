import type { IconName } from '#lib/components/icons.ts';
import type { MessageKey } from '#lib/i18n/messages.ts';
import type { DayOutcome, ReportReason, ReportValue } from './vendor-api';

export type Tone = 'success' | 'info' | 'danger' | 'accent' | 'neutral';

export interface Look {
	readonly icon: IconName;
	readonly tone: Tone;
	readonly label: MessageKey;
}

export const TONE_BADGE: Readonly<Record<Tone, string>> = {
	success: 'bg-success-soft text-success',
	info: 'bg-info-soft text-info',
	danger: 'bg-danger-soft text-danger',
	accent: 'bg-accent-soft text-accent-text',
	neutral: 'bg-canvas text-ink-subtle'
};

export const TONE_TEXT: Readonly<Record<Tone, string>> = {
	success: 'text-success',
	info: 'text-info',
	danger: 'text-danger',
	accent: 'text-ink',
	neutral: 'text-ink-subtle'
};

export const REPORT_LOOK: Readonly<Record<ReportValue, Look>> = {
	RAMAI: { icon: 'up', tone: 'success', label: 'report.RAMAI' },
	BIASA: { icon: 'flat', tone: 'info', label: 'report.BIASA' },
	SEPI: { icon: 'down', tone: 'danger', label: 'report.SEPI' }
};

export const REASON_LOOK: Readonly<Record<ReportReason, Look>> = {
	SEPI_ORANG: { icon: 'users', tone: 'accent', label: 'reason.SEPI_ORANG' },
	BANYAK_SAINGAN: { icon: 'store', tone: 'danger', label: 'reason.BANYAK_SAINGAN' },
	HUJAN: { icon: 'umbrella', tone: 'info', label: 'reason.HUJAN' },
	DILARANG_ATAU_PUNGUTAN: { icon: 'ban', tone: 'danger', label: 'reason.DILARANG_ATAU_PUNGUTAN' },
	TIDAK_SAMPAI: { icon: 'close', tone: 'neutral', label: 'reason.TIDAK_SAMPAI' },
	LAINNYA: { icon: 'dots', tone: 'neutral', label: 'reason.LAINNYA' }
};

export const OUTCOME_LOOK: Readonly<Record<DayOutcome, Look>> = {
	LEBIH_LAKU: { icon: 'up', tone: 'success', label: 'outcome.LEBIH_LAKU' },
	SAMA: { icon: 'flat', tone: 'info', label: 'outcome.SAMA' },
	KURANG_LAKU: { icon: 'down', tone: 'danger', label: 'outcome.KURANG_LAKU' }
};
