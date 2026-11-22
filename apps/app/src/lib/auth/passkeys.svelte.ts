import { deletePasskey, listPasskeys, renamePasskey, type Passkey } from './auth-api';
import { deviceLabel, passkeySupported, registerPasskey } from './passkey';

export type PasskeyLoad = 'loading' | 'ready' | 'error';
export type PasskeyAction = 'idle' | 'busy' | 'added' | 'failed';

export class PasskeyList {
	items = $state<Passkey[]>([]);
	load = $state<PasskeyLoad>('loading');
	supported = $state<boolean>();
	action = $state<PasskeyAction>('idle');

	async refresh(): Promise<void> {
		this.load = 'loading';
		this.supported ??= await passkeySupported();
		try {
			this.items = await listPasskeys();
			this.load = 'ready';
		} catch {
			this.load = 'error';
		}
	}

	async add(): Promise<boolean> {
		return this.#run(async () => {
			await registerPasskey(deviceLabel(navigator.userAgent));
			this.items = await listPasskeys();
		}, 'added');
	}

	async rename(id: string, label: string): Promise<boolean> {
		return this.#run(async () => {
			const updated = await renamePasskey(id, label);
			this.items = this.items.map((item) => (item.id === id ? updated : item));
		});
	}

	async remove(id: string): Promise<boolean> {
		return this.#run(async () => {
			await deletePasskey(id);
			this.items = this.items.filter((item) => item.id !== id);
		});
	}

	async #run(action: () => Promise<void>, done: PasskeyAction = 'idle'): Promise<boolean> {
		this.action = 'busy';
		try {
			await action();
			this.action = done;
			return true;
		} catch {
			this.action = 'failed';
			return false;
		}
	}
}
