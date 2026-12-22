import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { describeFailure, money, Occupancy, Product, Statement, YourMenuApi } from './yourmenu-api';

@Component({
  imports: [ReactiveFormsModule],
  template: `
    <h1>Administração</h1>
    @if (message) { <p role="status">{{ message }}</p> }
    @if (error) { <p role="alert">{{ error }}</p> }
    <div class="grid">
      <section class="panel">
        <h2>Mesas</h2>
        <form (submit)="$event.preventDefault(); open()">
          <label>Número da mesa<input type="number" min="1" [formControl]="tableNumber"></label>
          <button [disabled]="busy || tableNumber.invalid">Abrir mesa</button>
        </form>
        <form (submit)="$event.preventDefault(); lookUp()">
          <label>Código da ocupação<input [formControl]="occupancyId"></label>
          <button class="secondary" [disabled]="busy || occupancyId.invalid">Consultar ocupação</button>
        </form>
        @if (occupancy) {
          <p><strong>Mesa {{ occupancy.tableNumber }}</strong> · {{ occupancy.closedAt ? 'Fechada' : 'Aberta' }}</p>
          @if (!occupancy.closedAt) {
            <label>Link para os clientes<input readonly [value]="joinLink(occupancy.occupancyId)"></label>
            @if (confirmClose) {
              <p>O fechamento apaga os cadastros desta mesa e descarta os rascunhos.</p>
              <button [disabled]="busy" (click)="close()">Confirmar fechamento</button>
              <button class="secondary" (click)="confirmClose = false">Voltar</button>
            } @else { <button class="secondary" (click)="confirmClose = true">Fechar mesa</button> }
          }
          <ul>@for (tab of occupancy.tabs || []; track tab.tabNumber) {
            <li>Comanda {{ tab.tabNumber }} <span>{{ money(tab.closedTotal) }}</span></li>
          }</ul>
        }
      </section>
      <section class="panel">
        <h2>Baixa de pagamento</h2>
        <form (submit)="$event.preventDefault(); find()">
          <label>Número da comanda<input inputmode="numeric" [formControl]="tabNumber"></label>
          <button [disabled]="busy || tabNumber.invalid">Buscar</button>
        </form>
        @if (statement; as selected) {
          <p><strong>Comanda {{ selected.tab.tabNumber }}</strong> · Mesa {{ selected.tab.tableNumber }}</p>
          <ul>@for (item of selected.items; track $index) {
            <li>{{ item.quantity }} × {{ item.name }} <span>{{ money(item.unitPrice) }}</span></li>
          }</ul>
          <p class="total">{{ money(selected.tab.closedTotal) }}</p>
          @if (selected.payment; as payment) {
            <p>Pago · {{ money(payment.amount) }} · {{ payment.administrator }}</p>
          } @else if (selected.tab.closedAt && selected.tab.closedTotal !== null) {
            <label class="check"><input type="checkbox" [formControl]="confirmed"> Conferi o pagamento integral na plataforma do restaurante</label>
            <button [disabled]="busy || !confirmed.value" (click)="settle()">Registrar baixa</button>
          } @else {
            <p class="hint">{{ selected.tab.closedAt ? 'O total histórico está indisponível.' : 'A mesa ainda está aberta.' }}</p>
          }
        }
      </section>
    </div>
    <section class="panel catalogue">
      <h2>Catálogo do estabelecimento</h2>
      <button class="secondary" (click)="loadProducts()" [disabled]="busy">Atualizar catálogo</button>
      <ul>@for (item of products; track item.menuItemId) {
        <li><span>{{ item.name }} · {{ money(item.unitPrice) }} · {{ item.available ? 'Disponível' : 'Inativo' }}</span>
          <button class="secondary" (click)="editProduct(item)">Editar</button></li>
      } @empty { <li>Nenhum produto cadastrado.</li> }</ul>
      <form [formGroup]="product" (ngSubmit)="saveProduct()">
        <label>Nome<input formControlName="name" maxlength="120"></label>
        <label>Preço em reais<input formControlName="unitPrice" inputmode="decimal" placeholder="24,90"></label>
        <label class="check"><input type="checkbox" formControlName="alcoholic"> Bebida alcoólica</label>
        <label class="check"><input type="checkbox" formControlName="available"> Disponível no cardápio</label>
        <div><button [disabled]="busy || product.invalid">{{ editingProduct ? 'Salvar alterações' : 'Adicionar produto' }}</button>
        @if (editingProduct) { <button type="button" class="secondary" (click)="editProduct()">Cancelar edição</button> }</div>
      </form>
    </section>
  `
})
export class Admin implements OnInit {
  private readonly change = inject(ChangeDetectorRef);
  private readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  readonly money = money;
  readonly tableNumber = new FormControl(1, { nonNullable: true, validators: [Validators.required, Validators.min(1)] });
  readonly occupancyId = new FormControl('', { nonNullable: true, validators: [
    Validators.required, Validators.pattern(/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/i)
  ] });
  readonly tabNumber = new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/^[1-9][0-9]*$/)] });
  readonly confirmed = new FormControl(false, { nonNullable: true });
  readonly product = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(120)] }),
    unitPrice: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/^[0-9]{1,17}([.,][0-9]{1,2})?$/)] }),
    alcoholic: new FormControl(false, { nonNullable: true }),
    available: new FormControl(true, { nonNullable: true }),
  });
  products: Product[] = [];
  editingProduct?: string;

  ngOnInit() { void this.loadProducts(); }

  async loadProducts() {
    await this.perform(async () => { this.products = await this.api.inventory(); });
  }

  editProduct(item?: Product) {
    this.editingProduct = item?.menuItemId;
    this.product.reset({
      name: item?.name ?? '', unitPrice: item?.unitPrice ?? '',
      alcoholic: item?.alcoholic ?? false, available: item?.available ?? true
    });
  }

  async saveProduct() {
    const product = this.product.getRawValue();
    await this.perform(async () => {
      await this.api.saveProduct({ ...product, unitPrice: product.unitPrice.replace(',', '.') }, this.editingProduct);
      this.editProduct();
      this.products = await this.api.inventory();
    }, 'Catálogo atualizado.');
  }

  occupancy: Occupancy | null = null;
  statement: Statement | null = null;
  confirmClose = false;
  message = '';
  error = '';
  busy = false;

  joinLink(id: string) { return new URL(`/${this.api.slug}/mesa/${id}`, location.origin).href; }

  async open() {
    await this.perform(async () => {
      this.occupancy = await this.api.open(this.tableNumber.value);
      this.occupancyId.setValue(this.occupancy.occupancyId);
      this.confirmClose = false;
    }, 'Mesa aberta.');
  }

  async lookUp() {
    this.confirmClose = false;
    this.occupancy = null;
    await this.perform(async () => { this.occupancy = await this.api.occupancy(this.occupancyId.value); });
  }

  async close() {
    const id = this.occupancy?.occupancyId;
    if (!id) return;
    await this.perform(async () => {
      this.occupancy = await this.api.close(id);
      this.confirmClose = false;
    }, 'Mesa fechada.');
  }

  async find() {
    this.confirmed.reset();
    this.statement = null;
    await this.perform(async () => { this.statement = await this.api.statement(this.tabNumber.value); });
  }

  async settle() {
    const number = this.statement?.tab.tabNumber;
    if (!number || !this.confirmed.value) return;
    await this.perform(async () => { this.statement = await this.api.settle(number); }, 'Baixa registrada.');
  }

  private async perform(action: () => Promise<void>, message = '') {
    this.error = '';
    this.message = '';
    this.busy = true;
    try {
      await action();
      this.message = message;
    } catch (failure) {
      this.error = describeFailure(failure);
      if ((failure as { status?: number })?.status === 401) await this.router.navigate(this.api.route('equipe'));
    } finally {
      this.change.markForCheck();
      this.busy = false;
    }
  }
}
