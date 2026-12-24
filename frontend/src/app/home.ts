import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { LicenseContact } from './license-contact';
import { MenuDemo } from './menu-demo';

@Component({
  imports: [MenuDemo, LicenseContact],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home {}

@Component({
  imports: [RouterLink],
  template: `
    <section class="panel narrow">
      <h1>Endereço indisponível</h1>
      <p>Confira o link do estabelecimento ou peça um novo link à equipe.</p>
      <a routerLink="/">Página inicial</a>
    </section>
  `
})
export class Unavailable {}
