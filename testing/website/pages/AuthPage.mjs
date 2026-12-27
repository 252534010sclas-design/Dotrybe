export class WebAuthPage {
  constructor(page) {
    this.page = page;
  }
  async gotoLogin() {
    await this.page.goto('/login');
  }
  async selectAdminTab() {
    await this.page.getByRole('button', { name: 'Admin Login' }).click();
  }
  async selectUserTab() {
    await this.page.getByRole('button', { name: 'User Login' }).click();
  }
}
