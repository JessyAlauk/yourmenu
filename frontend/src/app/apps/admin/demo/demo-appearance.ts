import { Component, effect, input, signal } from '@angular/core';

export type Appearance = 'system' | 'light' | 'dark';
export const appearanceKey = (scope: string) => 'yourmenu-demo-aparencia-' + scope;
export function readAppearance(scope: string): Appearance {
  try {
    const value = localStorage.getItem(appearanceKey(scope));
    return value === 'light' || value === 'dark' ? value : 'system';
  } catch { return 'system'; }
}
export function saveAppearance(scope: string, value: Appearance) {
  try { localStorage.setItem(appearanceKey(scope), value); } catch { /* Em memória quando o armazenamento não está disponível. */ }
}
@Component({
  selector: 'demo-appearance',
  host: { class: 'relative inline-block' },
  template: `<details #picker (keydown.escape)="picker.open = false; trigger.focus()">
    <summary #trigger aria-label="Aparência" class="cursor-pointer list-none rounded-lg px-3 py-2 text-xl">◐</summary>
    <div class="demo-theme-menu absolute right-0 z-10 mt-1 grid gap-1 rounded-lg p-2 shadow-lg">
      @for (option of options; track option.value) {
        <button type="button" [attr.aria-pressed]="active() === option.value" (click)="selecionar(option.value); picker.open = false; trigger.focus()">
          {{ option.label }} @if (active() === option.value) { <span aria-hidden="true">✓</span> }
        </button>
      }
    </div>
  </details>`
})
export class DemoAppearance {
  readonly scope = input.required<string>();
  readonly active = signal<Appearance>('system');
  readonly options: { value: Appearance; label: string }[] = [
    { value: 'system', label: 'Padrão do dispositivo' }, { value: 'light', label: 'Claro' }, { value: 'dark', label: 'Escuro' }
  ];
  constructor() {
    effect(() => this.active.set(readAppearance(this.scope())));
  }
  selecionar(value: Appearance) {
    this.active.set(value);
    saveAppearance(this.scope(), value);
  }
}
