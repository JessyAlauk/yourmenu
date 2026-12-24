import { Routes } from '@angular/router';
import { guard } from '../../yourmenu-api';
import { Customer } from '../shared/customer';
import { PublicMenu } from './public-menu';

export const menuRoutes: Routes = [
  { path: '', pathMatch: 'full', component: PublicMenu },
  { path: 'cardapio', component: Customer, canActivate: [guard], data: { role: 'CUSTOMER', page: 'menu' } }
];
