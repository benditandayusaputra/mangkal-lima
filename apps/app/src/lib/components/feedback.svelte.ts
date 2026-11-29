import type { IconName } from './icons';

export type FeedbackTone = 'success' | 'danger';

export interface FeedbackMessage {
	readonly title: string;
	readonly body?: string;
	readonly tone?: FeedbackTone;
	readonly icon?: IconName;
}

class Feedback {
	current = $state<FeedbackMessage>();

	show(message: FeedbackMessage): void {
		this.current = message;
	}

	close(): void {
		this.current = undefined;
	}
}

export const feedback = new Feedback();
