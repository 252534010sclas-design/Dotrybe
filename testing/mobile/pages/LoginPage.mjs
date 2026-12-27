export class MobileLoginPage {
  constructor(driver) {
    this.driver = driver;
  }
  get userTab() { return this.driver.$('id=com.example.dotrybe:id/textViewUserLogin'); }
  get adminTab() { return this.driver.$('id=com.example.dotrybe:id/textViewAdminLogin'); }
  get emailInput() { return this.driver.$('id=com.example.dotrybe:id/editTextEmail'); }
  get passwordInput() { return this.driver.$('id=com.example.dotrybe:id/editTextPassword'); }
  get loginButton() { return this.driver.$('id=com.example.dotrybe:id/buttonLogin'); }
  get forgotPasswordLink() { return this.driver.$('id=com.example.dotrybe:id/textViewForgotPassword'); }
}
