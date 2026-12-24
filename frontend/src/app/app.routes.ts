import { Routes } from '@angular/router';
import { operationalAdminRoute } from './apps/admin/admin.routes';
import { menuRoutes } from './apps/menu/menu.routes';
import { tabRoutes } from './apps/tab/tab.routes';
import { Home, Unavailable } from './home';
import { Kitchen } from './kitchen';
import { Login } from './login';
import { enterEstablishment, guard } from './yourmenu-api';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: Home },
  { path: '_indisponivel', component: Unavailable },
  { path: 'demo/painel', children: [
    { path: '', pathMatch: 'full', redirectTo: '/_indisponivel' },
    { path: '**', redirectTo: '/_indisponivel' },
  ] },
  { path: ':slug', canActivate: [enterEstablishment], children: [
    ...menuRoutes,
    ...tabRoutes,
    { path: 'equipe', component: Login },
    { path: 'cozinha', component: Kitchen, canActivate: [guard], data: { role: 'KITCHEN' } },
    operationalAdminRoute,
    { path: '**', component: Unavailable },
  ] },
  { path: '**', component: Unavailable },
];
