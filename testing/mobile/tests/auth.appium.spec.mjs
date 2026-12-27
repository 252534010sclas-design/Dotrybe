/**
 * Appium Android Automation Suite for Dotrybe
 * Requires: Appium 2.x + UiAutomator2 + Android Emulator/Device
 */
import assert from 'node:assert/strict';
import { appiumConfig } from '../config/appium.config.mjs';
import { MobileLoginPage } from '../pages/LoginPage.mjs';

export async function runMobileSmoke(driver) {
  const login = new MobileLoginPage(driver);
  await login.adminTab.click();
  const forgotVisible = await login.forgotPasswordLink.isDisplayed().catch(() => false);
  assert.equal(forgotVisible, false, 'Admin tab must hide Forgot Password link');
  await login.userTab.click();
  assert.ok(await login.loginButton.isDisplayed(), 'Login button must be visible');
  console.log('Mobile Appium smoke checks passed against', appiumConfig.capabilities['appium:appPackage']);
}
