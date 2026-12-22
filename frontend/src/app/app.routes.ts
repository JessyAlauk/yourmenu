import { Routes } from '@angular/router';
import { Admin } from './admin';
import { Customer, JoinCustomer } from './customer';
import { Home, PublicMenu, Unavailable } from './home';
import { Kitchen } from './kitchen';
import { Login } from './login';
import { enterEstablishment, guard } from './yourmenu-api';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: Home },
  { path: '_indisponivel', component: Unavailable },
  { path: ':slug', canActivate: [enterEstablishment], children: [
    { path: '', pathMatch: 'full', component: PublicMenu },
    { path: 'mesa/:codigo', component: JoinCustomer },
    { path: 'cardapio', component: Customer, canActivate: [guard], data: { role: 'CUSTOMER', page: 'menu' } },
    { path: 'comanda', component: Customer, canActivate: [guard], data: { role: 'CUSTOMER', page: 'tab' } },
    { path: 'equipe', component: Login },
    { path: 'cozinha', component: Kitchen, canActivate: [guard], data: { role: 'KITCHEN' } },
    { path: 'admin', component: Admin, canActivate: [guard], data: { role: 'ADMIN' } },
    { path: '**', component: Unavailable },
  ] },
  { path: '**', component: Unavailable },
];
