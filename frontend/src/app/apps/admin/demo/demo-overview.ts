import { Component, computed, ElementRef, inject, effect, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { DemoState } from './demo-state';
import { dataLocal, dinheiro, numeroMesa } from './demo-model';
import { dataAnterior, gerarRelatorios, Periodo } from './demo-reports';

@Component({ templateUrl: './demo-overview.html', imports: [ReactiveFormsModule] })
export class DemoOverview {
  readonly state = inject(DemoState);
  readonly hoje = dataLocal();
  readonly dinheiro = dinheiro;
  readonly numeroMesa = numeroMesa;
  readonly periodo = new FormGroup({
    tipo: new FormControl<Periodo>('hoje', { nonNullable: true }),
    de: new FormControl(dataAnterior(new Date(), 6), { nonNullable: true }),
    ate: new FormControl(this.hoje, { nonNullable: true })
  });
  private readonly filtro = toSignal(this.periodo.valueChanges, { initialValue: this.periodo.getRawValue() });
  readonly relatorio = computed(() => {
    const { tipo, de, ate } = this.filtro();
    return gerarRelatorios(tipo ?? 'hoje', de ?? '', ate ?? '');
  });
  readonly tipo = computed(() => this.filtro().tipo);
  readonly emUso = computed(() => this.state.mesas().filter(mesa => mesa.emUso).length);
  readonly resultado = viewChild<ElementRef<HTMLElement>>('resultado');
  constructor() {
    effect(onCleanup => {
      const relatorio = this.relatorio();
      const element = this.resultado()?.nativeElement;
      if (relatorio.erro || !globalThis.matchMedia?.('(prefers-reduced-motion: no-preference)').matches) return;
      const animation = element?.animate?.([{ opacity: .45, transform: 'translateY(4px)' }, { opacity: 1, transform: 'none' }], { duration: 220, easing: 'ease-out' });
      onCleanup(() => animation?.cancel());
    });
  }
}
