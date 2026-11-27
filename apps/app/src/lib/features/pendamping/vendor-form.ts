import type { MessageKey } from '#lib/i18n/messages.ts';
import type {
	GeoPoint,
	ProductType,
	VehicleType,
	WorkDay
} from '#lib/features/pedagang/vendor-api.ts';
import { isValidWorkRange } from '#lib/features/pedagang/work-hours.ts';
import type { AgeGroup, VendorDetail, VendorRegistration, VendorUpdate } from './companion-api';

export interface VendorForm {
	nickname: string;
	product: ProductType | undefined;
	vehicle: VehicleType | undefined;
	ageGroup: AgeGroup | undefined;
	workStart: string;
	workEnd: string;
	workDays: WorkDay[];
	home: GeoPoint | undefined;
	phone: string;
	sendToCompanion: boolean;
	consentData: boolean;
	consentWhatsapp: boolean;
	consentPilot: boolean;
}

export interface VendorEditForm extends VendorForm {
	remindersEnabled: boolean;
	trialOptIn: boolean;
	keepPhone: boolean;
}

export type FormField =
	| 'nickname'
	| 'product'
	| 'vehicle'
	| 'ageGroup'
	| 'days'
	| 'hours'
	| 'home'
	| 'phone'
	| 'whatsapp'
	| 'consent';

export type FormErrors = Partial<Record<FormField, MessageKey>>;

export const WORK_DAYS: readonly WorkDay[] = [
	'MONDAY',
	'TUESDAY',
	'WEDNESDAY',
	'THURSDAY',
	'FRIDAY',
	'SATURDAY',
	'SUNDAY'
];

const PHONE_PATTERN = /^\+[1-9]\d{7,14}$/;
const PHONE_SEPARATORS = /[\s().-]/g;
const LOCAL_PREFIX = /^0/;
const COUNTRY_PREFIX = /^62/;

export function emptyForm(): VendorForm {
	return {
		nickname: '',
		product: undefined,
		vehicle: undefined,
		ageGroup: undefined,
		workStart: '06:00',
		workEnd: '17:00',
		workDays: WORK_DAYS.filter((day) => day !== 'SUNDAY'),
		home: undefined,
		phone: '',
		sendToCompanion: false,
		consentData: false,
		consentWhatsapp: false,
		consentPilot: false
	};
}

export function normalizePhone(raw: string): string | undefined | null {
	const digits = raw.replace(PHONE_SEPARATORS, '');
	if (digits === '') return undefined;
	const international = digits.replace(LOCAL_PREFIX, '+62').replace(COUNTRY_PREFIX, '+62');
	return PHONE_PATTERN.test(international) ? international : null;
}

function choiceErrors(form: VendorForm): FormErrors {
	const errors: FormErrors = {};
	if (form.product === undefined) errors.product = 'companion.form.error.choice';
	if (form.vehicle === undefined) errors.vehicle = 'companion.form.error.choice';
	if (form.ageGroup === undefined) errors.ageGroup = 'companion.form.error.choice';
	return errors;
}

function contactErrors(form: VendorForm): FormErrors {
	const errors: FormErrors = {};
	const phone = normalizePhone(form.phone);
	if (phone === null) errors.phone = 'companion.form.error.phone';
	const wantsWhatsapp = phone !== undefined || form.sendToCompanion;
	if (wantsWhatsapp && !form.consentWhatsapp) errors.whatsapp = 'companion.form.error.whatsapp';
	if (!form.consentData) errors.consent = 'companion.form.error.consent';
	return errors;
}

export function validate(form: VendorForm): FormErrors {
	const errors: FormErrors = { ...choiceErrors(form), ...contactErrors(form) };
	if (form.nickname.trim() === '') errors.nickname = 'companion.form.error.nickname';
	if (form.workDays.length === 0) errors.days = 'companion.form.error.days';
	if (!isValidWorkRange(form.workStart, form.workEnd)) errors.hours = 'companion.form.error.hours';
	if (form.home === undefined) errors.home = 'companion.form.error.home';
	return errors;
}

function profile(form: VendorForm, errors: FormErrors) {
	const { product, vehicle, ageGroup, home } = form;
	if (product === undefined || vehicle === undefined || ageGroup === undefined) return undefined;
	if (home === undefined || Object.keys(errors).length > 0) return undefined;
	return {
		nickname: form.nickname.trim(),
		product,
		vehicle,
		ageGroup,
		home,
		workStart: form.workStart,
		workEnd: form.workEnd,
		workDays: WORK_DAYS.filter((day) => form.workDays.includes(day)),
		waPhone: normalizePhone(form.phone) ?? undefined,
		sendToCompanion: form.sendToCompanion
	};
}

export function editForm(vendor: VendorDetail): VendorEditForm {
	return {
		nickname: vendor.nickname,
		product: vendor.product,
		vehicle: vendor.vehicle,
		ageGroup: vendor.ageGroup,
		workStart: vendor.workStart,
		workEnd: vendor.workEnd,
		workDays: [...vendor.workDays],
		home: { ...vendor.home },
		phone: vendor.waPhone ?? '',
		sendToCompanion: vendor.sendToCompanion,
		consentData: true,
		consentWhatsapp: true,
		consentPilot: false,
		remindersEnabled: vendor.remindersEnabled,
		trialOptIn: vendor.trialOptIn,
		keepPhone: vendor.waPhone != null
	};
}

export function validateEdit(form: VendorEditForm): FormErrors {
	const errors = validate(form);
	if (form.keepPhone && normalizePhone(form.phone) === undefined) {
		errors.phone = 'companion.form.error.phoneKept';
	}
	return errors;
}

export function toUpdate(form: VendorEditForm): VendorUpdate | undefined {
	const fields = profile(form, validateEdit(form));
	if (fields === undefined) return undefined;
	return { ...fields, remindersEnabled: form.remindersEnabled, trialOptIn: form.trialOptIn };
}

export function toRegistration(form: VendorForm): VendorRegistration | undefined {
	const fields = profile(form, validate(form));
	if (fields === undefined) return undefined;
	return {
		...fields,
		consentDataProcessing: form.consentData,
		consentWhatsapp: form.consentWhatsapp,
		consentPilotStudy: form.consentPilot
	};
}
