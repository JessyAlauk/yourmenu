import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { describeFailure, YourMenuApi } from './yourmenu-api';

@Component({
  imports: [ReactiveFormsModule],
  template: `
    <section class="panel narrow">
      <h1>Acesso da equipe</h1>
      <form [formGroup]="form" (ngSubmit)="login()">
        <label>Usuário<input formControlName="username" autocomplete="username"></label>
        <label>Senha<input formControlName="password" type="password" autocomplete="current-password"></label>
        <button [disabled]="form.invalid || busy">{{ busy ? 'Entrando…' : 'Entrar' }}</button>
      </form>
      @if (error) { <p role="alert">{{ error }}</p> }
    </section>
  `
})
export class Login {
  private readonly change = inject(ChangeDetectorRef);
  private readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly form = new FormGroup({
    username: new FormControl('', { nonNullable: true, validators: Validators.required }),
    password: new FormControl('', { nonNullable: true, validators: Validators.required })
  });
  error = '';
  busy = false;

  async login() {
    this.busy = true;
    this.error = '';
    try {
      const { username, password } = this.form.getRawValue();
      await this.api.login(username, password);
      const session = await this.api.session();
      const section = this.route.snapshot.queryParamMap.get('painel');
      const adminSection = ['inicio', 'mesas', 'catalogo', 'comandas', 'personalizacao'].find(path => path === section);
      const destination = session.role === 'KITCHEN' ? this.api.route('cozinha') : this.api.route('admin', adminSection);
      await this.router.navigate(destination);
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.change.markForCheck();
      this.form.controls.password.reset();
      this.busy = false;
    }
  }
}
