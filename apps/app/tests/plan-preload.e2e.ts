import { expect, test } from '@playwright/test';
import { mockVendorApi } from './vendor-api-mock';

test('/p starts its API requests before the app boots and sends each only once', async ({
	page
}) => {
	await mockVendorApi(page);
	const apiRequests: string[] = [];
	page.on('request', (request) => {
		const { pathname } = new URL(request.url());
		if (pathname === '/api/v1/me/plan' || pathname === '/api/v1/auth/me')
			apiRequests.push(pathname);
	});
	await page.goto('/p');
	await expect(page.getByRole('heading', { level: 2, name: 'Lokbin Tebet Timur' })).toBeVisible();
	await expect(page.locator('link[rel="preload"][as="fetch"]')).toHaveCount(2);
	expect(apiRequests.sort()).toEqual(['/api/v1/auth/me', '/api/v1/me/plan']);
});

test('other pages do not preload the vendor plan', async ({ page }) => {
	await page.goto('/peta');
	await expect(page.locator('link[rel="preload"][as="fetch"]')).toHaveCount(0);
});
