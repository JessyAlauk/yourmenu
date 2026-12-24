import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { describeFailure, MenuSettings, money, Product, YourMenuApi } from '../../yourmenu-api';
import { contrastingText } from './contrasting-text';

@Component({
  template: `
    @if (branding; as menu) {
      <header class="rounded-xl bg-cover bg-center p-5 mb-5" [style.background-color]="menu.primaryColor"
        [style.background-image]="menu.coverId ? 'linear-gradient(#0009,#0009),url(' + api.menuMedia(menu.coverId) + ')' : null"
        [style.color]="menu.coverId ? '#fff' : menu.primaryColor ? textColor(menu.primaryColor) : null">
        @if (menu.logoId) { <img class="size-14 rounded object-cover mb-3" [src]="api.menuMedia(menu.logoId)" alt="Logo do estabelecimento"> }
        <h1>{{ api.establishment?.name }}</h1>
        @if (menu.description) { <p class="whitespace-pre-wrap">{{ menu.description }}</p> }
      </header>
    } @else {
      <h1>{{ api.establishment?.name }}</h1>
    }
    <h2>Cardápio</h2>
    <p class="hint">Para pedir, use o link da sua mesa.</p>
    @if (error) { <p role="alert">{{ error }} <button class="secondary" (click)="load()">Tentar novamente</button></p> }
    @if (loading) { <p role="status">Carregando…</p> }
    <section class="grid rounded-xl" [style.background-color]="branding?.backgroundColor" [class.p-3]="branding?.backgroundColor">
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
  readonly textColor = contrastingText;
  branding: MenuSettings | null = null;
  products: Product[] = [];
  loading = true;
  error = '';

  ngOnInit() {
    void this.load();
    void this.loadBranding();
  }

  private async loadBranding() {
    try {
      this.branding = await this.api.publishedMenu();
      this.change.markForCheck();
    } catch {
      // The public inventory remains usable when personalization is unavailable.
    }
  }

  async load() {
    this.loading = true;
    this.error = '';
    try { this.products = await this.api.menu(); }
    catch (error) { this.error = describeFailure(error); }
    finally { this.loading = false; this.change.markForCheck(); }
  }
}
