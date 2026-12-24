import { Component } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-license-contact',
  imports: [ReactiveFormsModule],
  template: `
    <form class="license-form" [formGroup]="form" (ngSubmit)="submit()" aria-describedby="licenca-aviso">
      <div class="license-fields">
        <div>
          <label for="licenca-empresa">Nome da empresa</label>
          <input id="licenca-empresa" formControlName="empresa" autocomplete="organization" required
                 [attr.aria-invalid]="showError('empresa')"
                 [attr.aria-describedby]="showError('empresa') ? 'licenca-empresa-erro' : null">
          @if (showError('empresa')) {
            <p id="licenca-empresa-erro" role="alert">Informe o nome da empresa.</p>
          }
        </div>
        <div>
          <label for="licenca-email">E-mail para retorno</label>
          <input id="licenca-email" formControlName="email" type="email" autocomplete="email" required
                 [attr.aria-invalid]="showError('email')"
                 [attr.aria-describedby]="showError('email') ? 'licenca-email-erro' : null">
          @if (showError('email')) {
            <p id="licenca-email-erro" role="alert">Informe um e-mail válido.</p>
          }
        </div>
      </div>
      <button type="submit" aria-label="Enviar pelo WhatsApp">
        <svg width="21" height="21" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true" focusable="false">
          <path d="M17.47 14.38c-.3-.15-1.76-.87-2.04-.97s-.47-.15-.67.15-.77.97-.94 1.17-.35.22-.65.07-1.26-.46-2.4-1.48a9 9 0 0 1-1.66-2.06c-.17-.3-.02-.46.13-.61.14-.13.3-.35.45-.52s.2-.3.3-.5.05-.37-.03-.52-.67-1.62-.92-2.22c-.24-.58-.49-.5-.67-.51h-.57c-.2 0-.52.07-.8.37s-1.04 1.02-1.04 2.49 1.07 2.89 1.22 3.09 2.1 3.21 5.08 4.5c.71.31 1.26.49 1.7.63.71.23 1.36.2 1.88.12.57-.09 1.76-.72 2.01-1.42s.25-1.3.17-1.42-.27-.2-.57-.35M12.04 21.8h-.01a9.9 9.9 0 0 1-5.03-1.38l-.36-.21-3.74.98 1-3.65-.24-.38a9.9 9.9 0 1 1 8.38 4.64m8.42-18.32A11.9 11.9 0 0 0 1.75 17.83L.06 24l6.31-1.65a11.9 11.9 0 0 0 5.66 1.44h.01A11.9 11.9 0 0 0 20.46 3.48"/>
        </svg>
        Enviar
      </button>
      <p class="license-note" id="licenca-aviso">
        O WhatsApp abre com a mensagem pronta para você escolher o destinatário. Use dados fictícios para testar.
      </p>
    </form>
  `,
  styles: `
.license-form { max-width: 640px; margin-top: 22px; }
.license-fields { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 230px), 1fr)); gap: 14px; }
.license-form label { display: block; margin: 0 0 6px; padding: 0; background: transparent; font-size: .95rem; cursor: default; }
.license-form input { width: 100%; font: inherit; padding: 11px 12px; border: 1px solid var(--borda); border-radius: 8px; color: #321419; }
.license-form button { display: inline-flex; align-items: center; gap: 9px; margin-block: 14px 8px; padding: 12px 18px; font: inherit; font-weight: 750; color: #fff; background: #176746; border: 0; border-radius: 8px; cursor: pointer; }
.contact :focus-visible { outline-color: #ffc8aa; }
.license-note { font-size: .88rem; color: #ffdbce; }

[role="alert"] { color: #ffd6c8; margin: 5px 0 0; }
:focus-visible { outline-color: #ffc8aa; }

  `
})
export class LicenseContact {
  protected readonly form = new FormGroup({
    empresa: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/\S/)] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] })
  });

  protected showError(field: 'empresa' | 'email'): boolean {
    const control = this.form.controls[field];
    return control.touched && control.invalid;
  }

  protected submit(): void {
    const { empresa, email } = this.form.getRawValue();
    this.form.setValue({ empresa: empresa.trim(), email: email.trim() });
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const whatsapp = new URL('https://wa.me/');
    const message = [
      'Olá! Gostaria de saber mais sobre a licença do Mesa no Ponto.',
      'Empresa: ' + empresa.trim(),
      'E-mail para retorno: ' + email.trim()
    ].join('\n');
    whatsapp.searchParams.set('text', message);
    window.open(whatsapp.href, '_blank', 'noopener,noreferrer');
  }
}
