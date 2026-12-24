import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { DemoState } from './demo-state';
import { Status, dinheiro, numeroMesa, totalComanda } from './demo-model';
import { DemoDialog } from './demo-dialog';
import { DemoCommandDetail } from './demo-command-detail';
import { DemoCommandForm } from './demo-command-form';

@Component({ templateUrl: './demo-commands.html', imports: [ReactiveFormsModule, DemoDialog, DemoCommandDetail, DemoCommandForm] })
export class DemoCommands {
  readonly state = inject(DemoState);
  readonly numeroMesa = numeroMesa;
  readonly dinheiro = dinheiro;
  readonly total = totalComanda;
  readonly statuses: Status[] = ['Aberta', 'Aguardando baixa', 'Paga', 'Cancelada'];
  readonly filtros = new FormGroup({ numero: new FormControl('', { nonNullable: true }), status: new FormControl<Status | ''>('', { nonNullable: true }) });
  private readonly filtro = toSignal(this.filtros.valueChanges, { initialValue: this.filtros.getRawValue() });
  readonly comandas = computed(() => this.state.filtrarComandas(this.filtro().numero ?? '', this.filtro().status ?? ''));
  readonly detalhe = signal<number | null>(null);
  readonly manual = signal(false);
}
