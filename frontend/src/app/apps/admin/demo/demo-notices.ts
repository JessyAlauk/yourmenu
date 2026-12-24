import { Component, Injectable, OnDestroy, effect, inject, signal, viewChild, ElementRef } from '@angular/core';

@Injectable()
export class DemoNotices implements OnDestroy {
  readonly atual = signal<{ mensagem: string; erro: boolean } | null>(null);
  private timer?: ReturnType<typeof setTimeout>;
  mostrar(mensagem: string, erro = false) {
    this.fechar();
    this.atual.set({ mensagem, erro });
    this.timer = setTimeout(() => this.fechar(), 5000);
  }
  falha(error: unknown) { this.mostrar(error instanceof Error ? error.message : 'Não foi possível concluir.', true); }
  fechar() {
    clearTimeout(this.timer);
    this.atual.set(null);
  }
  ngOnDestroy() { this.fechar(); }
}

@Component({
  selector: 'demo-notices',
  template: `<div #notice popover="manual" class="demo-notice rounded-xl p-3 shadow-lg" role="status" aria-atomic="true">
    @if (notices.atual(); as item) {
      <div class="flex items-center justify-between gap-3">
        <p>{{ item.mensagem }}</p>
        <button type="button" aria-label="Fechar aviso" (click)="notices.fechar()">×</button>
      </div>
      <div #bar class="demo-notice-bar" [class.demo-error]="item.erro" aria-hidden="true"></div>
    }
  </div>`
})
export class DemoNoticeRegion {
  readonly notices = inject(DemoNotices);
  readonly notice = viewChild<ElementRef<HTMLElement>>('notice');
  readonly bar = viewChild<ElementRef<HTMLElement>>('bar');
  constructor() {
    effect(onCleanup => {
      const item = this.notices.atual();
      const notice = this.notice()?.nativeElement;
      if (!notice) return;
      if (!item) { notice.hidePopover?.(); return; }
      notice.showPopover?.();
      const reduced = globalThis.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
      const animation = this.bar()?.nativeElement.animate?.([{ transform: 'scaleX(1)' }, { transform: 'scaleX(0)' }],
        { duration: 5000, easing: reduced ? 'steps(5, end)' : 'linear', fill: 'forwards' });
      onCleanup(() => animation?.cancel());
    });
  }
}
