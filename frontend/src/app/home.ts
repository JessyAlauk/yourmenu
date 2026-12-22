import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { describeFailure, money, Product, YourMenuApi } from './yourmenu-api';

@Component({
  template: `
    <section class="hero">
      <h1>Do cardápio à cozinha, tudo no ponto.</h1>
      <p>O Mesa no Ponto conecta os pedidos de cada mesa ao preparo na cozinha e organiza as comandas do restaurante.</p>
    </section>
    <section class="grid">
      <article class="panel"><h2>Na mesa</h2><p>Abra o link do estabelecimento ou da sua mesa para ver o cardápio.</p></article>
      <article class="panel"><h2>Na cozinha</h2><p>A equipe acompanha os pedidos e atualiza cada etapa até a entrega.</p></article>
      <article class="panel"><h2>No atendimento</h2><p>A administração acompanha as comandas e registra o pagamento externo.</p></article>
    </section>
  `
})
export class Home {}

@Component({
  imports: [RouterLink],
  template: `
    <section class="panel narrow">
      <h1>Endereço indisponível</h1>
      <p>Confira o link do estabelecimento ou peça um novo link à equipe.</p>
      <a routerLink="/">Página inicial</a>
    </section>
  `
})
export class Unavailable {}

@Component({
  template: `
    <h1>{{ api.establishment?.name }}</h1>
    <h2>Cardápio</h2>
    <p class="hint">Para pedir, use o link da sua mesa.</p>
    @if (error) { <p role="alert">{{ error }} <button class="secondary" (click)="load()">Tentar novamente</button></p> }
    @if (loading) { <p role="status">Carregando…</p> }
    <section class="grid">
      @for (product of products; track product.menuItemId) {
        <article class="panel"><h2>{{ product.name }}</h2><p>{{ money(product.unitPrice) }}</p>
        @if (product.alcoholic) { <p class="hint">Bebida alcoólica</p> }</article>
      } @empty { @if (!loading && !error) { <p>Nenhum item disponível.</p> } }
    </section>
  `
})
export class PublicMenu implements OnInit {
  private readonly change = inject(ChangeDetectorRef);
  readonly api = inject(YourMenuApi);
  readonly money = money;
  products: Product[] = [];
  loading = true;
  error = '';

  ngOnInit() { void this.load(); }

  async load() {
    this.loading = true;
    this.error = '';
    try { this.products = await this.api.menu(); }
    catch (error) { this.error = describeFailure(error); }
    finally { this.loading = false; this.change.markForCheck(); }
  }
}
