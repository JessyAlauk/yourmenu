import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Comanda, dinheiro, numeroMesa, totalComanda } from './demo-model';
import { DemoState } from './demo-state';
import { DemoNotices } from './demo-notices';
import { DemoDialog } from './demo-dialog';
import { DemoCommandDetail } from './demo-command-detail';
import { DemoCommandForm } from './demo-command-form';

type Etapa = 'mesa' | 'manual' | 'excluir' | 'fechar' | 'fechada' | 'comanda';

@Component({ templateUrl: './demo-tables.html', imports: [ReactiveFormsModule, DemoDialog, DemoCommandDetail, DemoCommandForm] })
export class DemoTables {
  readonly state = inject(DemoState);
  private notices = inject(DemoNotices);
  readonly cadastro = signal(false);
  readonly etapa = signal<Etapa | null>(null);
  readonly mesa = signal(0);
  readonly comanda = signal(0);
  readonly fechadas = signal<Comanda[]>([]);
  readonly selecionada = computed(() => this.state.mesas().find(mesa => mesa.numero === this.mesa()));
  readonly quantidade = new FormControl<number | null>(1);
  readonly vinculo = new FormControl<number | null>(null);
  readonly dinheiro = dinheiro;
  readonly total = totalComanda;
  readonly numeroMesa = numeroMesa;
  readonly titulo = computed(() => {
    switch (this.etapa()) {
      case 'manual': return 'Abrir comanda manualmente';
      case 'excluir': return 'Excluir Mesa ' + numeroMesa(this.mesa()) + '?';
      case 'fechar': return 'Fechar atendimento?';
      case 'fechada': return 'Mesa ' + numeroMesa(this.mesa()) + ' liberada';
      case 'comanda': return 'Comanda #' + this.comanda();
      default: return 'Mesa ' + numeroMesa(this.mesa());
    }
  });
  cadastrar() {
    try {
      const novas = this.state.cadastrarMesas(this.quantidade.value ?? 0);
      this.cadastro.set(false);
      this.quantidade.setValue(1);
      this.notices.mostrar(novas.length === 1 ? `Mesa ${numeroMesa(novas[0].numero)} cadastrada.` :
        `${novas.length} mesas cadastradas, de ${numeroMesa(novas[0].numero)} a ${numeroMesa(novas[novas.length - 1].numero)}.`);
    } catch (error) { this.notices.falha(error); }
  }
  abrir(numero: number, etapa: Etapa) {
    this.mesa.set(numero);
    this.vinculo.reset();
    this.etapa.set(etapa);
  }
  excluir() {
    try { this.state.excluirMesa(this.mesa()); this.etapa.set(null); this.notices.mostrar('Mesa excluída.'); }
    catch (error) { this.notices.falha(error); }
  }
  vincular() {
    try { this.state.vincular(this.mesa(), Number(this.vinculo.value)); this.vinculo.reset(); this.notices.mostrar('Comanda vinculada à mesa.'); }
    catch (error) { this.notices.falha(error); }
  }
  solicitarFechamento() {
    if (this.state.abertas(this.mesa()).some(item => item.entregaPendente)) {
      this.notices.mostrar('Conclua a entrega antes de fechar o atendimento.', true);
      return;
    }
    this.etapa.set('fechar');
  }
  fechar() {
    try { this.fechadas.set(this.state.fecharMesa(this.mesa())); this.etapa.set('fechada'); }
    catch (error) { this.notices.falha(error); }
  }
  entregar(numero: number) {
    try { this.state.entregar(numero); } catch (error) { this.notices.falha(error); }
  }
  verComanda(numero: number) { this.comanda.set(numero); this.etapa.set('comanda'); }
}
