import { describe, expect, it } from 'vitest';
import vendorExample from '../../../../../../docs/api/examples/companion-vendor.json' with { type: 'json' };
import type { VendorDetail } from './companion-api';
import {
	editForm,
	emptyForm,
	normalizePhone,
	toRegistration,
	toUpdate,
	validate,
	type VendorForm
} from './vendor-form';

function filled(overrides: Partial<VendorForm> = {}): VendorForm {
	return {
		...emptyForm(),
		nickname: ' Pak Darto ',
		product: 'KOPI',
		vehicle: 'SEPEDA',
		ageGroup: 'AGE_60_PLUS',
		home: { lat: -6.2297, lng: 106.8532 },
		consentData: true,
		...overrides
	};
}

describe('normalizePhone', () => {
	it('turns local numbers into the international format', () => {
		expect(normalizePhone('0812 3456 7890')).toBe('+6281234567890');
		expect(normalizePhone('62-812-3456-789')).toBe('+628123456789');
		expect(normalizePhone('+62 812 3456 7890')).toBe('+6281234567890');
	});

	it('treats an empty field as no number and a short one as invalid', () => {
		expect(normalizePhone('  ')).toBeUndefined();
		expect(normalizePhone('0812')).toBeNull();
		expect(normalizePhone('08ab')).toBeNull();
	});
});

describe('validate', () => {
	it('lists every missing answer in an empty form', () => {
		expect(Object.keys(validate(emptyForm())).sort()).toEqual(
			['ageGroup', 'consent', 'home', 'nickname', 'product', 'vehicle'].sort()
		);
	});

	it('asks for WhatsApp consent only when messages will be sent', () => {
		expect(validate(filled()).whatsapp).toBeUndefined();
		expect(validate(filled({ phone: '081234567890' })).whatsapp).toBe(
			'companion.form.error.whatsapp'
		);
		expect(validate(filled({ sendToCompanion: true, consentWhatsapp: true }))).toEqual({});
	});

	it('allows a shift that ends after midnight but not a zero length one', () => {
		expect(validate(filled({ workStart: '18:00', workEnd: '02:00' })).hours).toBeUndefined();
		expect(validate(filled({ workStart: '06:00', workEnd: '06:00' })).hours).toBe(
			'companion.form.error.hours'
		);
	});

	it('rejects a shift shorter than one hour like the backend does', () => {
		expect(validate(filled({ workStart: '06:00', workEnd: '06:30' })).hours).toBe(
			'companion.form.error.hours'
		);
	});
});

describe('toRegistration', () => {
	it('builds the API request from a valid form', () => {
		const request = toRegistration(
			filled({ phone: '0812 3456 7890', consentWhatsapp: true, workDays: ['FRIDAY', 'MONDAY'] })
		);
		expect(request).toMatchObject({
			nickname: 'Pak Darto',
			waPhone: '+6281234567890',
			workDays: ['MONDAY', 'FRIDAY'],
			consentDataProcessing: true,
			consentWhatsapp: true,
			consentPilotStudy: false
		});
	});

	it('returns nothing while the form has errors', () => {
		expect(toRegistration(filled({ consentData: false }))).toBeUndefined();
	});
});

describe('editing a vendor', () => {
	const vendor = vendorExample.body as VendorDetail;

	it('starts from the saved settings and sends them back unchanged', () => {
		expect(toUpdate(editForm(vendor))).toEqual({
			nickname: vendor.nickname,
			product: vendor.product,
			vehicle: vendor.vehicle,
			ageGroup: vendor.ageGroup,
			home: vendor.home,
			workStart: vendor.workStart,
			workEnd: vendor.workEnd,
			workDays: vendor.workDays,
			waPhone: vendor.waPhone,
			removeWaPhone: false,
			consentWhatsapp: true,
			sendToCompanion: vendor.sendToCompanion,
			remindersEnabled: vendor.remindersEnabled,
			trialOptIn: vendor.trialOptIn
		});
	});

	it('asks the API to remove a number that was cleared', () => {
		const form = { ...editForm(vendor), phone: '', consentWhatsapp: false };
		expect(toUpdate(form)).toMatchObject({ removeWaPhone: true, consentWhatsapp: false });
		expect(toUpdate(form)?.waPhone).toBeUndefined();
		expect(toUpdate({ ...form, hadPhone: false })?.removeWaPhone).toBe(false);
	});

	it('keeps asking for WhatsApp consent while a number is kept', () => {
		const form = { ...editForm(vendor), consentWhatsapp: false };
		expect(validate(form).whatsapp).toBe('companion.form.error.whatsapp');
		expect(toUpdate(form)).toBeUndefined();
	});
});
