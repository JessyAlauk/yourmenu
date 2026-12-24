import { ComponentFixture, TestBed } from '@angular/core/testing';
import { beforeEach, describe, expect, it } from 'vitest';
import { MenuDemo } from './menu-demo';

describe('Cardápio de exemplo', () => {
  let fixture: ComponentFixture<MenuDemo>;
  let host: HTMLElement;

  beforeEach(() => {
    fixture = TestBed.createComponent(MenuDemo);
    host = fixture.nativeElement;
    fixture.detectChanges();
  });

  function add(name: string): void {
    host.querySelector<HTMLButtonElement>(`button[aria-label="Adicionar ${name}"]`)!.click();
    fixture.detectChanges();
  }

  function selectDrinks(): void {
    host.querySelector<HTMLLabelElement>('label[for="demo-bebidas"]')!.click();
    fixture.detectChanges();
  }

  function orderText(): string {
    return host.querySelector('.order')!.textContent.replace(/\s+/g, ' ');
  }

  function sendButton(): HTMLButtonElement {
    return host.querySelector<HTMLButtonElement>('.send')!;
  }

  it('TU-01 identifica o exemplo e mostra pratos com preços em reais', () => {
    expect(host.textContent).toContain('Cardápio de exemplo');
    expect(host.querySelector('.items')!.textContent.replace(/\s+/g, ' ')).toContain('R$ 32,00');
    expect(host.querySelector('#demo-pratos')).toHaveProperty('checked', true);
  });

  it('TU-02 mostra bebidas e preserva a seleção anterior', () => {
    add('Hambúrguer da casa');
    selectDrinks();
    const items = host.querySelector('.items')!.textContent;
    expect(items).toContain('Limonada da casa');
    expect(items).not.toContain('Hambúrguer da casa');
    expect(orderText()).toContain('1 × Hambúrguer da casa');
  });

  it('TU-03 informa que o pedido está vazio e desabilita o envio', () => {
    expect(orderText()).toContain('Nenhum item adicionado.');
    expect(sendButton().disabled).toBe(true);
  });

  it('TU-04 acumula quantidades e soma os preços', () => {
    add('Hambúrguer da casa');
    add('Hambúrguer da casa');
    selectDrinks();
    add('Limonada da casa');
    expect(orderText()).toContain('2 × Hambúrguer da casa');
    expect(orderText()).toContain('1 × Limonada da casa');
    expect(orderText()).toContain('3 itens · Total R$ 76,00');
  });

  it('TU-05 confirma a simulação e permite começar outro pedido', () => {
    add('Hambúrguer da casa');
    sendButton().click();
    fixture.detectChanges();

    const status = host.querySelector('[role="status"]')!;
    expect(status.textContent).toContain('Pedido da mesa 12 enviado à cozinha na simulação.');
    expect(orderText()).toContain('Nenhum item adicionado.');
    expect(sendButton().disabled).toBe(true);

    add('Risoto de cogumelos');
    expect(status.textContent).toBe('');
    expect(orderText()).toContain('1 × Risoto de cogumelos');
    expect(orderText()).toContain('1 item · Total R$ 39,00');
  });
});
