import { test,expect } from '@playwright/test';
import AxeBuilder from '@axe-core/playwright';
import { login } from '../fixtures/api';
for (const theme of ['light','dark'] as const) {
  for (const [path,title] of [['/','Retos disponibles'],['/login','Iniciar sesión'],['/historial','Historial'],['/panel','Panel']]) {
    test(theme+' accessibility on '+path+(path==='/'?'':' @pending-ui'), async ({page}) => {
      await page.emulateMedia({colorScheme:theme});
      if (path==='/historial' || path==='/panel') await login(page);
      await page.goto('/#'+path);
      await expect(page.getByRole('heading',{name:title,exact:true})).toBeVisible();
      if (path==='/') await expect(page.getByRole('article')).toHaveCount(3);
      const { violations } = await new AxeBuilder({page}).analyze();
      expect(violations.filter(v => ['serious','critical'].includes(v.impact ?? ''))).toEqual([]);
    });
  }
}
