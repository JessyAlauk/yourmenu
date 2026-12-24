import { Routes } from '@angular/router';
import { guard } from '../../yourmenu-api';
import { Customer, JoinCustomer } from '../shared/customer';

export const tabRoutes: Routes = [
  { path: 'mesa/:codigo', component: JoinCustomer },
  { path: 'comanda', component: Customer, canActivate: [guard], data: { role: 'CUSTOMER', page: 'tab' } }
];
