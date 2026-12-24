import { Route } from '@angular/router';
import { guard } from '../../yourmenu-api';
import { Admin } from './admin';
import { AdminShell } from './admin-shell';
import { AdminCustomization } from './admin-customization';
import { DemoNotices } from './demo/demo-notices';

export const operationalAdminRoute: Route = {
  path: 'admin',
  component: AdminShell,
  providers: [DemoNotices],
  canActivateChild: [guard],
  data: { role: 'ADMIN' },
  children: [
    { path: '', pathMatch: 'full', redirectTo: 'inicio' },
    { path: 'inicio', component: Admin, data: { section: 'inicio', role: 'ADMIN' } },
    { path: 'mesas', component: Admin, data: { section: 'mesas', role: 'ADMIN' } },
    { path: 'catalogo', component: Admin, data: { section: 'catalogo', role: 'ADMIN' } },
    { path: 'comandas', component: Admin, data: { section: 'comandas', role: 'ADMIN' } },
    { path: 'personalizacao', component: AdminCustomization, data: { role: 'ADMIN' } },
    { path: '**', redirectTo: 'inicio' },
  ],
};
