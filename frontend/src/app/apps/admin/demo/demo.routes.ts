import { Routes } from '@angular/router';
import { DemoShell } from './demo-shell';
import { DemoState } from './demo-state';
import { DemoNotices } from './demo-notices';

export const demoRoutes: Routes = [{
  path: '', component: DemoShell, providers: [DemoState, DemoNotices], children: [
    { path: '', pathMatch: 'full', redirectTo: 'inicio' },
    { path: 'inicio', loadComponent: () => import('./demo-overview').then(module => module.DemoOverview) },
    { path: 'mesas', loadComponent: () => import('./demo-tables').then(module => module.DemoTables) },
    { path: 'catalogo', loadComponent: () => import('./demo-catalog').then(module => module.DemoCatalog) },
    { path: 'comandas', loadComponent: () => import('./demo-commands').then(module => module.DemoCommands) },
    { path: 'personalizacao', loadComponent: () => import('./demo-customization').then(module => module.DemoCustomization) }
  ]
}];
