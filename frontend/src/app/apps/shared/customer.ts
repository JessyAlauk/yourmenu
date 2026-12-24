import { ChangeDetectorRef, Component, inject, OnInit, OnDestroy } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { describeFailure, itemStatus, money, Product, Tab, YourMenuApi } from '../../yourmenu-api';

@Component({
  imports: [ReactiveFormsModule],
  template: `
    <section class="panel narrow">
      <h1>{{ tableNumber === null ? 'Entre na mesa' : 'Mesa ' + tableNumber }}</h1>
      @if (tableNumber !== null) {
      <form [formGroup]="form" (ngSubmit)="join()">
        <label>Telefone<input formControlName="phone" type="tel" autocomplete="tel" placeholder="(11) 99999-9999"></label>
        <label>Data de nascimento<input formControlName="birth" type="date" autocomplete="bday"></label>
        <p class="hint">Seu cadastro é apagado ao fechar a mesa.</p>
        <button [disabled]="form.invalid || busy">{{ busy ? 'Entrando…' : 'Ver cardápio' }}</button>
      </form>
      } @else if (!error) { <p role="status">Consultando mesa…</p> }
      @if (error) { <p role="alert">{{ error }}</p> }
    </section>
  `
})
export class JoinCustomer implements OnInit {
  private readonly change = inject(ChangeDetectorRef);
  readonly api = inject(YourMenuApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly form = new FormGroup({
    phone: new FormControl('', { nonNullable: true, validators: Validators.required }),
    birth: new FormControl('', { nonNullable: true, validators: Validators.required })
  });
  busy = false;
  error = '';

  tableNumber: number | null = null;

  async ngOnInit() {
    try { this.tableNumber = (await this.api.availability(this.route.snapshot.paramMap.get('codigo')!)).tableNumber; }
    catch (failure) { this.error = describeFailure(failure); }
    finally { this.change.markForCheck(); }
  }

  async join() {
    const id = this.route.snapshot.paramMap.get('codigo')!;
    const { phone, birth } = this.form.getRawValue();
    this.busy = true;
    this.error = '';
    try {
      await this.api.join(id, phone, birth);
      localStorage.setItem(this.api.ingressKey, id);
      await this.router.navigate(this.api.route('cardapio'));
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.change.markForCheck();
      this.busy = false;
    }
  }
}

@Component({
  imports: [RouterLink],
  template: `
    <div class="heading"><h1>{{ isMenu ? 'Cardápio' : 'Minha comanda' }}</h1>
    <a [routerLink]="api.route(isMenu ? 'comanda' : 'cardapio')">{{ isMenu ? 'Ver comanda' : 'Voltar ao cardápio' }}</a></div>
    @if (tab) { <p class="hint">Mesa {{ tab.tableNumber }} · Comanda {{ tab.tabNumber }}</p> }
    @if (error) { <p role="alert">{{ error }} <button class="secondary" (click)="load()">Atualizar</button></p> }
    @if (loading) { <p role="status">Carregando…</p> }
    @if (isMenu) {
      <section class="grid">
        @for (product of products; track product.menuItemId) {
          <article class="panel">
            <h2>{{ product.name }}</h2>
            <p>{{ money(product.unitPrice) }}</p>
            @if (product.alcoholic) { <p class="hint">Bebida alcoólica</p> }
            <label>Quantidade <input type="number" min="0" max="99" [value]="quantities[product.menuItemId] || 0"
              (input)="quantity(product.menuItemId, $event)"></label>
          </article>
        } @empty { @if (!loading) { <p>Nenhum item disponível.</p> } }
      </section>
      @if (products.length) {
        <div class="action"><button (click)="create()" [disabled]="working || !hasItems">Criar pedido</button></div>
      }
    } @else if (tab) {
      @for (order of tab.orders; track order.orderId) {
        <section class="panel order">
          <h2>{{ orderLabels[order.status] || order.status }}</h2>
          <ul>@for (item of order.items; track item.orderItemId) {
            <li>{{ item.quantity }} × {{ item.name }} <span>{{ itemStatus[item.status] }}</span></li>
          }</ul>
          <p class="total">{{ money(order.total) }}</p>
          @if (order.status === 'DRAFT') {
            <button [disabled]="working" (click)="send(order.orderId)">Enviar para a cozinha</button>
          }
        </section>
      } @empty { <p>Nenhum pedido nesta comanda.</p> }
    }
  `
})
export class Customer implements OnInit, OnDestroy {
  private readonly change = inject(ChangeDetectorRef);
  readonly api = inject(YourMenuApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly isMenu = this.route.snapshot.data['page'] === 'menu';
  readonly money = money;
  readonly itemStatus = itemStatus;
  readonly orderLabels: Record<string, string> = {
    DRAFT: 'Rascunho', QUEUED: 'Enviando para a cozinha', IN_KITCHEN: 'Na cozinha', CLOSED: 'Entregue'
  };
  products: Product[] = [];
  quantities: Record<string, number> = {};
  tab: Tab | null = null;
  error = '';
  loading = true;
  working = false;
  private timer?: ReturnType<typeof setInterval>;

  ngOnInit() {
    void this.load();
    if (!this.isMenu) this.timer = setInterval(() => void this.load(false), 5000);
  }
  ngOnDestroy() { clearInterval(this.timer); }

  async load(showLoading = true) {
    this.loading = showLoading;
    try {
      const session = await this.api.session('CUSTOMER');
      this.tab = await this.api.tab(session.tabId!);
      if (this.isMenu) this.products = (await this.api.menu()).filter(product => product.unitPrice !== null);
      this.error = '';
    } catch (failure) {
      this.error = describeFailure(failure);
      if ((failure as { status?: number })?.status === 401) {
        const ingress = localStorage.getItem(this.api.ingressKey);
        await this.router.navigate(ingress ? this.api.route('mesa', ingress) : this.api.route());
      }
    } finally {
      this.change.markForCheck();
      this.loading = false;
    }
  }

  quantity(id: string, event: Event) {
    const value = (event.target as HTMLInputElement).valueAsNumber;
    this.quantities[id] = Number.isInteger(value) && value > 0 && value <= 99 ? value : 0;
  }
  get hasItems() { return Object.values(this.quantities).some(value => value > 0); }

  async create() {
    if (!this.tab) return;
    this.working = true;
    try {
      await this.api.create(this.tab.tabId, Object.entries(this.quantities)
        .filter(([, quantity]) => quantity > 0).map(([menuItemId, quantity]) => ({ menuItemId, quantity })));
      await this.router.navigate(this.api.route('comanda'));
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.change.markForCheck();
      this.working = false;
    }
  }

  async send(id: string) {
    this.working = true;
    try {
      await this.api.send(id);
      await this.load();
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.change.markForCheck();
      this.working = false;
    }
  }
}
