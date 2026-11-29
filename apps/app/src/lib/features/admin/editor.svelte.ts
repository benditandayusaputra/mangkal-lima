import { ApiError, messageKeyForCode } from '#lib/api/errors.ts';
import type { MessageKey } from '#lib/i18n/messages.ts';
import type { Result } from './admin-forms';

export class Editor<Form, Request> {
	form = $state<Form>();
	editingId = $state<string>();
	error = $state<MessageKey>();
	busy = $state(false);
	saved = $state(false);
	removed = $state(false);
	removeError = $state<MessageKey>();
	readonly #toRequest: (form: Form) => Result<Request>;
	#initial = '';

	get dirty(): boolean {
		return this.form !== undefined && JSON.stringify(this.form) !== this.#initial;
	}

	constructor(toRequest: (form: Form) => Result<Request>) {
		this.#toRequest = toRequest;
	}

	open(form: Form, id?: string): void {
		this.form = form;
		this.#initial = JSON.stringify(form);
		this.editingId = id;
		this.error = undefined;
		this.saved = false;
		this.removed = false;
		this.removeError = undefined;
	}

	close(): void {
		this.form = undefined;
		this.editingId = undefined;
	}

	async save(send: (request: Request, id?: string) => Promise<unknown>): Promise<boolean> {
		if (this.form === undefined) return false;
		const result = this.#toRequest(this.form);
		if ('error' in result) {
			this.error = result.error;
			return false;
		}
		this.busy = true;
		try {
			await send(result.value, this.editingId);
			this.close();
			this.removed = false;
			this.saved = true;
			return true;
		} catch (error) {
			this.error = error instanceof ApiError ? messageKeyForCode(error.code) : 'errors.generic';
			return false;
		} finally {
			this.busy = false;
		}
	}

	async remove(send: () => Promise<unknown>): Promise<boolean> {
		this.saved = false;
		this.removed = false;
		this.removeError = undefined;
		try {
			await send();
			this.removed = true;
			return true;
		} catch (error) {
			this.removeError =
				error instanceof ApiError ? messageKeyForCode(error.code) : 'errors.generic';
			return false;
		}
	}
}
