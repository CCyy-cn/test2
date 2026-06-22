const { test, expect } = require('@playwright/test');

test('admin login smoke', async ({ page }) => {
  await page.goto('http://127.0.0.1:3302/#/login');
  await page.locator('select.role-select').selectOption('1');
  await page.getByPlaceholder('请输入手机号').fill('13077027569');
  await page.getByPlaceholder('请输入密码').fill('123456');
  await page.getByRole('button', { name: '登录系统' }).click();
  await expect(page).toHaveURL(/#\/sys\/usermanage|#\/layout/);
});
