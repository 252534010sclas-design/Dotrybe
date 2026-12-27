export const appiumConfig = {
  serverUrl: process.env.APPIUM_SERVER_URL || 'http://127.0.0.1:4723',
  capabilities: {
    platformName: 'Android',
    'appium:automationName': 'UiAutomator2',
    'appium:deviceName': process.env.ANDROID_DEVICE_NAME || 'Android Emulator',
    'appium:appPackage': process.env.ANDROID_APP_PACKAGE || 'com.example.dotrybe',
    'appium:appActivity': process.env.ANDROID_APP_ACTIVITY || '.MainActivity',
    'appium:noReset': true,
  },
};
