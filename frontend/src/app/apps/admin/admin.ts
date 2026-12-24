import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgTemplateOutlet } from '@angular/common';
import { DemoDialog } from './demo/demo-dialog';
import { AdministrativeReport, AdministrativeTab, AdministrativeTabDetail, AdministrativeTabStatus, AdministrativeTable, describeFailure, money, Occupancy, Product, Statement, YourMenuApi } from '../../yourmenu-api';

@Component({
  imports: [DemoDialog, NgTemplateOutlet, ReactiveFormsModule, RouterLink],
  templateUrl: './admin.html',
})
export class Admin implements OnInit {
  private readonly change = inject(ChangeDetectorRef);
  private readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly section = this.route.snapshot.data['section'] as 'mesas' | 'comandas' | 'catalogo' | 'inicio';
  readonly money = money;
  tableRegistration = false;
  productRegistration = false;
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
  products: Product[] | null = null;
  editingProduct?: string;

  readonly tableQuantity = new FormControl(1, { validators: [
    Validators.required, Validators.min(1), Validators.max(200), Validators.pattern(/^[0-9]+$/),
  ] });
  readonly tabFilter = new FormControl('', { nonNullable: true, validators: Validators.pattern(/^[1-9][0-9]{0,14}$/) });
  readonly statusFilter = new FormControl('', { nonNullable: true });
  readonly statusLabels: Record<AdministrativeTabStatus, string> = {
    OPEN: 'Aberta', AWAITING_PAYMENT: 'Aguardando baixa', PAID: 'Paga', CANCELLED: 'Cancelada',
  };
  readonly tabStatuses = Object.keys(this.statusLabels) as AdministrativeTabStatus[];
  readonly tabPageSize = 20;
  tabPage = 0;
  private appliedTabFilters = { number: '', status: '' };
  tables: AdministrativeTable[] | null = null;
  tabs: AdministrativeTab[] | null = null;
  tabDetail: AdministrativeTabDetail | null = null;

  readonly reportPeriod = new FormGroup({
    from: new FormControl('', { nonNullable: true, validators: Validators.required }),
    to: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });
  report: { from: string; to: string; data: AdministrativeReport } | null = null;

  ngOnInit() {
    switch (this.section) {
      case 'mesas': {
        const occupancy = this.route.snapshot.queryParamMap.get('ocupacao');
        void this.loadTables().then(() => occupancy ? this.lookUp(occupancy) : undefined);
        break;
      }
      case 'comandas': void this.loadTabs(); break;
      case 'catalogo': void this.loadProducts(); break;
    }
  }

  async selectTable(table: AdministrativeTable) {
    if (table.available) {
      await this.open(table.number);
      return;
    }

    if (table.occupancyId) await this.lookUp(table.occupancyId);
  }

  async loadReport() {
    const { from, to } = this.reportPeriod.getRawValue();
    if (this.reportPeriod.invalid || to < from) return;
    this.report = null;
    await this.perform(async () => {
      this.report = { from, to, data: await this.api.administrativeReport(from, to) };
    });
  }

  async loadTables() {
    await this.perform(async () => { this.tables = await this.api.administrativeTables(); });
  }

  async createTables() {
    const quantity = this.tableQuantity.value;
    if (this.tableQuantity.invalid || quantity === null) return;
    await this.perform(async () => {
      const created = await this.api.createTables(quantity);
      if (this.tables) this.tables = [...this.tables, ...created];
    }, 'Mesas cadastradas.', async () => { this.tables = await this.api.administrativeTables(); });
  }

  async loadTabs(page?: number) {
    const filters = page === undefined
      ? { number: this.tabFilter.value, status: this.statusFilter.value }
      : this.appliedTabFilters;
    await this.perform(async () => {
      this.tabs = await this.api.administrativeTabs(page ?? 0, this.tabPageSize, filters.number, filters.status);
      this.appliedTabFilters = filters;
      this.tabPage = page ?? 0;
      this.tabDetail = null;
    });
  }

  async showTab(number: number) {
    this.tabDetail = null;
    await this.perform(async () => { this.tabDetail = await this.api.administrativeTab(number); });
  }

  async loadProducts() {
    await this.perform(async () => { this.products = await this.api.inventory(); });
  }

  editProduct(item?: Product) {
    this.productRegistration = true;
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
      this.productRegistration = false;
    }, 'Catálogo atualizado.', async () => { this.products = await this.api.inventory(); });
  }

  occupancy: Occupancy | null = null;
  statement: Statement | null = null;
  confirmClose = false;
  message = '';
  error = '';
  busy = false;

  joinLink(id: string) { return new URL(`/${this.api.slug}/mesa/${id}`, location.origin).href; }

  async open(number = this.tableNumber.value) {
    await this.perform(async () => {
      this.occupancy = await this.api.open(number);
      this.occupancyId.setValue(this.occupancy.occupancyId);
      this.confirmClose = false;
    }, 'Mesa aberta.', async () => { this.tables = await this.api.administrativeTables(); });
  }

  async lookUp(id = this.occupancyId.value) {
    this.occupancyId.setValue(id);
    this.confirmClose = false;
    this.occupancy = null;
    await this.perform(async () => { this.occupancy = await this.api.occupancy(id); });
  }

  async close() {
    const id = this.occupancy?.occupancyId;
    if (!id) return;
    await this.perform(async () => {
      this.occupancy = await this.api.close(id);
      this.confirmClose = false;
    }, 'Mesa fechada.', () => this.refreshAttendance());
  }

  async find(number = this.tabNumber.value) {
    this.tabNumber.setValue(number);
    this.confirmed.reset();
    this.statement = null;
    await this.perform(async () => { this.statement = await this.api.statement(number); });
  }

  async settle() {
    const number = this.statement?.tab.tabNumber;
    if (!number || !this.confirmed.value) return;
    await this.perform(async () => {
      this.statement = await this.api.settle(number);
    }, 'Baixa registrada.', () => this.refreshAttendance());
  }

  private async refreshAttendance() {
    const { number, status } = this.appliedTabFilters;
    const selected = this.tabDetail?.tab.tabNumber;
    const [tables, tabs, detail] = await Promise.all([
      this.api.administrativeTables(),
      this.api.administrativeTabs(0, this.tabPageSize, number, status),
      selected ? this.api.administrativeTab(selected) : null,
    ]);
    this.tables = tables;
    this.tabs = tabs;
    this.tabPage = 0;
    this.tabDetail = detail;
  }

  private async perform(action: () => Promise<void>, message = '', refresh?: () => Promise<void>) {
    if (this.busy) return;
    this.error = '';
    this.message = '';
    this.busy = true;
    try {
      await action();
      this.message = message;
      await refresh?.();
    } catch (failure) {
      const error = describeFailure(failure);
      this.error = this.message ? `Falha ao atualizar os dados. ${error}` : error;
      if ((failure as { status?: number })?.status === 401) await this.router.navigate(this.api.route('equipe'), { queryParams: { painel: this.section } });
    } finally {
      this.change.markForCheck();
      this.busy = false;
    }
  }
}
