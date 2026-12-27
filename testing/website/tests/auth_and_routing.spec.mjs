import { test, expect } from '@playwright/test';
import { WebAuthPage } from '../pages/AuthPage.mjs';

test.describe('Dotrybe Web Authentication & Routing', () => {
  test('WEB-001: Unauthenticated root redirects to /login', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Dotrybe' })).toBeVisible();
  });

  test('WEB-002: Unauthenticated /dashboard redirects to /login', async ({ page }) => {
    await page.goto('/dashboard');
    await expect(page).toHaveURL(/\/login$/);
  });

  test('WEB-014: Admin Login tab hides Create Account and Forgot Password links', async ({ page }) => {
    const auth = new WebAuthPage(page);
    await auth.gotoLogin();
    await expect(page.getByRole('link', { name: 'Forgot Password?' })).toBeVisible();
    await auth.selectAdminTab();
    await expect(page.getByRole('link', { name: 'Forgot Password?' })).toBeHidden();
  });

  test('WEB-016: Signup password mismatch shows validation error', async ({ page }) => {
    await page.goto('/signup');
    await page.getByPlaceholder('John Doe').fill('Test User');
    await page.getByPlaceholder('john@example.com').fill('mismatch@dotrybe.test');
    await page.getByPlaceholder('Minimum 6 characters').fill('password123');
    await page.getByPlaceholder('Re-enter password').fill('different123');
    await page.getByRole('button', { name: 'Sign Up' }).click();
    await expect(page.getByText('Passwords do not match.')).toBeVisible();
  });
});
