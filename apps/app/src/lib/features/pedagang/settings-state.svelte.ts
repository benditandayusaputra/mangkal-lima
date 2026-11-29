import { feedback } from '#lib/components/feedback.svelte.ts';
import { t } from '#lib/i18n/messages.ts';
import { currentPosition } from './geolocation';
import { clearOfflineData } from './offline-store';
import {
	fetchSettings,
	revokeConsent,
	updateSettings,
	type SettingsUpdate,
	type VendorSettings
} from './vendor-api';

export type SettingsLoad = 'loading' | 'ready' | 'error';
export type SettingsSection = 'hours' | 'reminders' | 'trial' | 'goods' | 'home' | 'leave';
export type SaveState = 'idle' | 'busy' | 'saved' | 'failed';

export class SettingsState {
	settings = $state<VendorSettings>();
	load = $state<SettingsLoad>('loading');
	section = $state<SettingsSection>();
	save = $state<SaveState>('idle');

	async refresh(): Promise<void> {
		this.load = 'loading';
		try {
			this.settings = await fetchSettings();
			this.load = 'ready';
		} catch {
			this.load = 'error';
		}
	}

	stateOf(section: SettingsSection): SaveState {
		return this.section === section ? this.save : 'idle';
	}

	async update(section: SettingsSection, update: SettingsUpdate): Promise<boolean> {
		const saved = await this.#run(section, async () => {
			this.settings = await updateSettings(update);
		});
		if (saved) this.#announceSaved();
		return saved;
	}

	async useCurrentLocation(): Promise<void> {
		const saved = await this.#run('home', async () => {
			this.settings = await updateSettings({ home: await currentPosition() });
		});
		if (saved) this.#announceSaved();
	}

	#announceSaved(): void {
		feedback.show({ title: t('vendor.settings.saved'), body: t('vendor.settings.savedBody') });
	}

	async leave(): Promise<boolean> {
		return this.#run('leave', async () => {
			await revokeConsent();
			await clearOfflineData();
		});
	}

	async #run(section: SettingsSection, action: () => Promise<void>): Promise<boolean> {
		this.section = section;
		this.save = 'busy';
		try {
			await action();
			this.save = 'saved';
			return true;
		} catch {
			this.save = 'failed';
			return false;
		}
	}
}
