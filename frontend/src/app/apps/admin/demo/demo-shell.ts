import { Component, DestroyRef, inject, input, output, signal, ViewEncapsulation } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DemoAppearance } from './demo-appearance';
import { DemoNoticeRegion } from './demo-notices';

@Component({
  selector: 'demo-shell', encapsulation: ViewEncapsulation.None,
  templateUrl: './demo-shell.html', styleUrl: './demo-shell.css',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, DemoAppearance, DemoNoticeRegion]
})
export class DemoShell {
  readonly establishment = input('');
  readonly logoutError = input('');
  readonly loggingOut = input(false);
  readonly sair = output<void>();
  readonly sections = [
    { path: 'inicio', name: 'Início', icon: '⌂' }, { path: 'mesas', name: 'Mesas', icon: '▦' },
    { path: 'catalogo', name: 'Catálogo', icon: '▤' }, { path: 'comandas', name: 'Comandas', icon: '≡' },
    { path: 'personalizacao', name: 'Personalização', icon: '⚙' }
  ];
  private readonly narrow = globalThis.matchMedia?.('(max-width: 640px)');
  readonly collapsed = signal(this.narrow?.matches ?? false);
  constructor() {
    const destroy = inject(DestroyRef);
    const onResize = (event: MediaQueryListEvent) => this.collapsed.set(event.matches);
    this.narrow?.addEventListener('change', onResize);
    destroy.onDestroy(() => this.narrow?.removeEventListener('change', onResize));
    inject(Router).events.pipe(takeUntilDestroyed()).subscribe(event => {
      if (event instanceof NavigationEnd && this.narrow?.matches) this.collapsed.set(true);
    });
  }
}
