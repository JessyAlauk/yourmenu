import { Component, computed, inject, input, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { dinheiro, numeroMesa, totalComanda } from './demo-model';
import { DemoState } from './demo-state';
import { DemoNotices } from './demo-notices';

@Component({
  selector: 'demo-command-detail', imports: [ReactiveFormsModule],
  template: `@if (comanda(); as item) {
    <p class="mb-3"><strong>{{ item.numeroMesa ? 'Mesa ' + numeroMesa(item.numeroMesa) : 'Sem mesa' }}</strong> · <span class="demo-badge">{{ item.status }}</span></p>
    @if (cliente(); as cliente) {
      <section class="demo-card mb-3"><h3>Cliente</h3>
        <p>{{ cliente.nome }} {{ cliente.sobrenome }}</p><p>Telefone: {{ cliente.telefone }}</p>
        <p>Nascimento: {{ cliente.nascimento.split('-').reverse().join('/') }}</p>
        @if (cliente.email) { <p>E-mail: {{ cliente.email }}</p> }
      </section>
    }
    <section class="demo-card mb-3"><h3>Itens da comanda</h3>
      @for (produto of item.itens; track $index) {
        <p class="flex justify-between gap-3"><span>{{ produto.nome }}</span><strong>{{ dinheiro(produto.precoCentavos) }}</strong></p>
      } @empty { <p class="demo-muted">Nenhum item lançado.</p> }
      <p class="mt-2 flex justify-between gap-3"><strong>{{ item.status === 'Cancelada' ? 'Valor dos itens cancelados' : 'Total da comanda' }}</strong><strong>{{ dinheiro(total(item)) }}</strong></p>
    </section>
    @if (item.status === 'Cancelada') { <p>Cancelada por desistência do cliente. Sem valor a cobrar.</p> }
    @if (item.status === 'Aberta') {
      @if (cancelando()) {
        <p>Confirme que o cliente desistiu. A comanda ficará no histórico como Cancelada, sem cobrança.</p>
        @if (item.numeroMesa) { <p class="demo-muted">O atendimento da mesa continua aberto.</p> }
        <div class="mt-3 flex flex-wrap gap-2"><button (click)="cancelando.set(false)">Manter comanda</button><button class="demo-danger" (click)="cancelar()">Confirmar cancelamento</button></div>
      } @else { <button class="demo-danger" (click)="cancelando.set(true)">Cancelar comanda</button> }
    }
    @if (item.status === 'Aguardando baixa') {
      <label class="flex! flex-row items-center"><input type="checkbox" [formControl]="pagamento"> Conferi o pagamento integral fora do sistema</label>
      <button class="demo-primary mt-3" (click)="baixar()">Registrar baixa simulada</button>
    }
  }`
})
export class DemoCommandDetail {
  readonly numero = input.required<number>();
  private state = inject(DemoState);
  private notices = inject(DemoNotices);
  readonly comanda = computed(() => this.state.comandas().find(item => item.numero === this.numero()));
  readonly cliente = computed(() => this.state.cliente(this.comanda()?.telefoneCliente ?? ''));
  readonly dinheiro = dinheiro;
  readonly numeroMesa = numeroMesa;
  readonly total = totalComanda;
  readonly cancelando = signal(false);
  readonly pagamento = new FormControl(false, { nonNullable: true });
  cancelar() {
    try { this.state.cancelar(this.numero()); this.cancelando.set(false); this.notices.mostrar('Comanda cancelada.'); }
    catch (error) { this.notices.falha(error); }
  }
  baixar() {
    try { this.state.baixar(this.numero(), this.pagamento.value); this.notices.mostrar('Baixa simulada registrada.'); }
    catch (error) { this.notices.falha(error); }
  }
}
