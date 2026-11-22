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
		return this.#run(section, async () => {
			this.settings = await updateSettings(update);
		});
	}

	async useCurrentLocation(): Promise<void> {
		await this.#run('home', async () => {
			this.settings = await updateSettings({ home: await currentPosition() });
		});
	}

	async leave(): Promise<void> {
		await this.#run('leave', async () => {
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
