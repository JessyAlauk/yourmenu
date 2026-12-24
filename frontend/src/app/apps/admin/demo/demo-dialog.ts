import { Component, effect, ElementRef, input, output, viewChild } from '@angular/core';

@Component({
  selector: 'demo-dialog',
  template: `<dialog #dialog (close)="fechado.emit()" class="rounded-xl">
    <header class="mb-4 flex items-center justify-between gap-3">
      <h2 class="text-xl font-bold">{{ titulo() }}</h2>
      <button type="button" aria-label="Fechar" (click)="dialog.close()">×</button>
    </header>
    <ng-content />
  </dialog>`
})
export class DemoDialog {
  readonly titulo = input.required<string>();
  readonly fechado = output<void>();
  readonly dialog = viewChild<ElementRef<HTMLDialogElement>>('dialog');
  constructor() {
    effect(() => {
      const dialog = this.dialog()?.nativeElement;
      if (!dialog || dialog.open) return;
      if (typeof dialog.showModal === 'function') dialog.showModal();
      else dialog.setAttribute('open', '');
    });
  }
}
