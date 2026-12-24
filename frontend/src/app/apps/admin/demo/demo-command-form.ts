import { Component, inject, output } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Comanda, dataLocal } from './demo-model';
import { DemoState } from './demo-state';
import { DemoNotices } from './demo-notices';

@Component({
  selector: 'demo-command-form', imports: [ReactiveFormsModule],
  template: `<p class="demo-muted mb-3">Use este cadastro quando o cliente não conseguir abrir a comanda pelo link.</p>
    <form [formGroup]="form" (ngSubmit)="abrir()" class="grid gap-3">
      <label>Nome (opcional)<input formControlName="nome" maxlength="80" autocomplete="given-name"></label>
      <label>Sobrenome (opcional)<input formControlName="sobrenome" maxlength="80" autocomplete="family-name"></label>
      <label>E-mail (opcional)<input formControlName="email" type="email" maxlength="254" autocomplete="email"></label>
      <label>Telefone<input formControlName="telefone" type="tel" required maxlength="25" autocomplete="tel"></label>
      <label>Data de nascimento<input formControlName="nascimento" type="date" required [max]="hoje" autocomplete="bday"></label>
      <div><button class="demo-primary" type="submit">Abrir comanda</button></div>
    </form>`
})
export class DemoCommandForm {
  private state = inject(DemoState);
  private notices = inject(DemoNotices);
  readonly criada = output<Comanda>();
  readonly hoje = dataLocal();
  readonly form = new FormGroup({
    nome: new FormControl('', { nonNullable: true }), sobrenome: new FormControl('', { nonNullable: true }),
    email: new FormControl('', { nonNullable: true }),
    telefone: new FormControl('', { nonNullable: true, validators: Validators.required }),
    nascimento: new FormControl('', { nonNullable: true, validators: Validators.required })
  });
  abrir() {
    try {
      const comanda = this.state.abrirComanda(this.form.getRawValue());
      this.criada.emit(comanda);
      this.notices.mostrar(`Comanda #${comanda.numero} aberta.`);
    } catch (error) { this.notices.falha(error); }
  }
}
