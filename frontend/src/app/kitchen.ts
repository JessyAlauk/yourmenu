import { ChangeDetectorRef, Component, inject, OnDestroy, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { describeFailure, Item, itemStatus, Order, Status, YourMenuApi } from './yourmenu-api';

@Component({
  template: `
    <div class="heading"><h1>Cozinha</h1><button class="secondary" (click)="refresh()">Atualizar</button></div>
    @if (error) { <p role="alert">{{ error }}</p> }
    @if (loading) { <p role="status">Consultando fila…</p> }
    <section class="grid">
      @for (order of orders; track order.orderId) {
        <article class="panel">
          <h2>Mesa {{ order.tableNumber }}</h2>
          <ul>
            @for (item of order.items; track item.orderItemId) {
              <li>
                <div><strong>{{ item.quantity }} × {{ item.name }}</strong><div class="hint">{{ statuses[item.status] }}</div></div>
                @if (next[item.status]; as transition) {
                  <button [disabled]="updating" (click)="advance(order, item, transition.status)">{{ transition.label }}</button>
                }
              </li>
            }
          </ul>
        </article>
      } @empty { @if (!loading) { <p>Nenhum pedido na fila.</p> } }
    </section>
  `
})
export class Kitchen implements OnInit, OnDestroy {
  private readonly change = inject(ChangeDetectorRef);
  private readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  readonly statuses = itemStatus;
  readonly next: Partial<Record<Status, { status: Status; label: string }>> = {
    PENDING: { status: 'PREPARING', label: 'Iniciar' },
    PREPARING: { status: 'PREPARED', label: 'Marcar pronto' },
    PREPARED: { status: 'DELIVERED', label: 'Entregar' }
  };
  orders: Order[] = [];
  error = '';
  loading = true;
  updating = false;
  private timer?: ReturnType<typeof setInterval>;
  private refreshing = false;

  ngOnInit() {
    void this.refresh();
    this.timer = setInterval(() => { if (!this.updating) void this.refresh(); }, 4000);
  }
  ngOnDestroy() { clearInterval(this.timer); }

  async refresh() {
    if (this.refreshing) return;
    this.refreshing = true;
    try {
      this.orders = await this.api.kitchen();
      this.error = '';
    } catch (failure) {
      this.error = describeFailure(failure);
      if ((failure as { status?: number })?.status === 401) await this.router.navigate(this.api.route('equipe'));
    } finally {
      this.change.markForCheck();
      this.loading = false;
      this.refreshing = false;
    }
  }

  async advance(order: Order, item: Item, status: Status) {
    this.updating = true;
    try {
      await this.api.advance(order.orderId, item.orderItemId, status);
      await this.refresh();
    } catch (failure) {
      const message = describeFailure(failure);
      await this.refresh();
      this.error = message;
    } finally {
      this.change.markForCheck();
      this.updating = false;
    }
  }
}
