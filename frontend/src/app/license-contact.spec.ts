import { ComponentFixture, TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { LicenseContact } from './license-contact';

describe('Contato para licenciamento', () => {
  let fixture: ComponentFixture<LicenseContact>;
  let host: HTMLElement;

  beforeEach(() => {
    fixture = TestBed.createComponent(LicenseContact);
    host = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => vi.restoreAllMocks());

  function field(id: string): HTMLInputElement {
    return host.querySelector<HTMLInputElement>(`#licenca-${id}`)!;
  }

  function enter(id: string, value: string): void {
    const input = field(id);
    input.value = value;
    input.dispatchEvent(new Event('input', { bubbles: true }));
  }

  function submit(): void {
    host.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    fixture.detectChanges();
  }

  it.each([
    ['', 'teste@empresa.example', 'empresa'],
    ['   ', 'teste@empresa.example', 'empresa'],
    ['Bistrô', '', 'email'],
    ['Bistrô', 'inválido', 'email']
  ])('TU-06 indica campo inválido com empresa "%s" e e-mail "%s"', (company, email, invalidField) => {
    const open = vi.spyOn(window, 'open').mockReturnValue(null);
    enter('empresa', company);
    enter('email', email);
    submit();

    const invalidInput = field(invalidField);
    const errorId = invalidInput.getAttribute('aria-describedby');
    expect(invalidInput.getAttribute('aria-invalid')).toBe('true');
    expect(errorId).toBeTruthy();
    expect(host.querySelector(`#${errorId}`)?.textContent).toContain('Informe');
    expect(host.querySelector('button')?.getAttribute('aria-label')).toBe('Enviar pelo WhatsApp');
    expect(open).not.toHaveBeenCalled();
  });

  it('TU-07 prepara a mensagem e abre uma única vez sem número predefinido', () => {
    const open = vi.spyOn(window, 'open').mockReturnValue(null);
    enter('empresa', 'Bistrô & Cia');
    enter('email', 'teste@empresa.example');
    submit();

    expect(open).toHaveBeenCalledExactlyOnceWith(expect.any(String), '_blank', 'noopener,noreferrer');
    const url = new URL(String(open.mock.calls[0][0]));
    expect(url.origin).toBe('https://wa.me');
    expect(url.pathname).toBe('/');
    expect(url.searchParams.get('text')).toBe([
      'Olá! Gostaria de saber mais sobre a licença do Mesa no Ponto.',
      'Empresa: Bistrô & Cia',
      'E-mail para retorno: teste@empresa.example'
    ].join('\n'));
  });
});
