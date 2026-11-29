import { ApiError } from '#lib/api/errors.ts';
import { fetchMe, type SessionUser } from './auth-api';

export type ViewerStatus = 'checking' | 'signedIn' | 'signedOut';

class Viewer {
	status = $state<ViewerStatus>('checking');
	user = $state<SessionUser>();

	async load(): Promise<void> {
		try {
			this.user = await fetchMe();
			this.status = 'signedIn';
		} catch (error) {
			if (!(error instanceof ApiError)) throw error;
			this.user = undefined;
			this.status = 'signedOut';
		}
	}

	remember(user: SessionUser): void {
		this.user = user;
		this.status = 'signedIn';
	}

	forget(): void {
		this.user = undefined;
		this.status = 'signedOut';
	}
}

export const viewer = new Viewer();
