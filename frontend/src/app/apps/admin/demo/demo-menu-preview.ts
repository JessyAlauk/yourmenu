import { Component, computed, inject, input, signal } from '@angular/core';
import { DemoState } from './demo-state';
import { dinheiro } from './demo-model';
import { DemoAppearance } from './demo-appearance';

import { contrastingText as corTexto } from '../../menu/contrasting-text';

@Component({
  selector: 'demo-menu-preview', imports: [DemoAppearance],
  template: `<article class="demo-menu overflow-hidden rounded-xl"
    [attr.data-appearance]="theme.active()" [style.--menu-bg]="config().corFundo"
    style="background:light-dark(color-mix(in srgb,var(--menu-bg) 24%,#fffdf8),color-mix(in srgb,var(--menu-bg) 28%,#16191d));color:var(--demo-ink)">
    <header class="bg-cover bg-center p-3" [style.background-color]="config().corPrincipal"
      [style.background-image]="config().capa ? 'linear-gradient(#000a,#000a),url(' + config().capa + ')' : null"
      [style.color]="config().capa ? '#fff' : corTexto(config().corPrincipal)">
      <div class="flex justify-between gap-2">
        <div>@if (config().logo) { <img class="size-12 rounded object-cover" [src]="config().logo" alt="Logo do restaurante"> }
        <p>{{ publicado() ? 'Versão publicada' : 'Prévia do cardápio' }}</p><h2>Restaurante da Praça</h2></div>
        <demo-appearance #theme scope="cardapio" />
      </div>
      @if (config().descricao) { <p class="mt-2 whitespace-pre-wrap wrap-anywhere">{{ config().descricao }}</p> }
    </header>
    @if (ativa(); as categoria) {
      <nav class="flex gap-2 overflow-x-auto p-2" aria-label="Categorias do cardápio">
        @for (principal of principais(); track principal.id) {
          <button class="flex shrink-0 items-center gap-1" [attr.aria-pressed]="principal.id === categoria.id" (click)="selecionada.set(principal.id)">
            @if (principal.icone; as icone) { @if (icone.tipo === 'imagem') { <img class="size-5 object-contain" [src]="icone.valor" alt=""> } @else { <span aria-hidden="true">{{ icone.valor }}</span> } }
            {{ principal.nome }}
          </button>
        }
      </nav>
      <section class="p-3"><h3>{{ categoria.nome }}</h3>
        @if (categoria.descricao) { <p class="demo-muted">{{ categoria.descricao }}</p> }
        @for (grupo of grupos(); track grupo.id) {
          @if (grupo.id !== categoria.id) { <h4 class="mt-3 font-semibold">{{ grupo.nome }}</h4><p class="demo-muted">{{ grupo.descricao }}</p> }
          <ul class="grid gap-2">
            @for (item of itens(grupo.id); track item.id) {
              <li class="flex flex-wrap justify-between gap-2 py-2">
                @if (item.foto) { <img class="size-12 rounded object-cover" [src]="item.foto" alt=""> }
                <div class="min-w-0 grow wrap-anywhere"><strong>{{ item.nome }}</strong><p class="demo-muted">{{ item.descricao }}</p></div>
                <strong>{{ dinheiro(item.precoCentavos) }}</strong>
              </li>
            } @empty { @if (grupo.id !== categoria.id || grupos().length === 1) { <li class="demo-muted">Sem itens.</li> } }
          </ul>
        }
      </section>
    } @else { <p class="p-3">Nenhuma categoria visível.</p> }
  </article>`
})
export class DemoMenuPreview {
  readonly publicado = input(false);
  private state = inject(DemoState);
  readonly selecionada = signal<number | null>(null);
  readonly config = computed(() => this.publicado() ? this.state.publicado() : this.state.rascunho());
  private readonly visiveis = computed(() => this.state.categorias().filter(categoria => this.config().categoriasVisiveis.includes(categoria.id)));
  readonly principais = computed(() => this.visiveis().filter(categoria => !categoria.parentId));
  readonly ativa = computed(() => this.principais().find(categoria => categoria.id === this.selecionada()) ?? this.principais()[0]);
  readonly grupos = computed(() => {
    const ativa = this.ativa();
    return ativa ? [ativa, ...this.visiveis().filter(categoria => categoria.parentId === ativa.id)] : [];
  });
  readonly dinheiro = dinheiro;
  readonly corTexto = corTexto;
  itens(id: number) { return this.state.itens().filter(item => item.categoriaId === id); }
}
