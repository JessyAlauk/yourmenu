import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Router, CanActivateFn, ActivatedRouteSnapshot } from '@angular/router';
import { firstValueFrom } from 'rxjs';

export type Role = 'CUSTOMER' | 'KITCHEN' | 'ADMIN';
export type Status = 'PENDING' | 'PREPARING' | 'PREPARED' | 'DELIVERED';
export interface Session { role: Role; slug: string; tabId: string | null; tabNumber: number | null; occupancyId: string | null }
export interface Establishment { slug: string; name: string }
export interface Product { available: boolean; menuItemId: string; name: string; alcoholic: boolean; unitPrice: string | null }
export interface Item { orderItemId: string; name: string; quantity: number; status: Status }
export interface Order { orderId: string; status: string; tableNumber: number; total: string; items: Item[] }
export interface Tab { tabId: string; tabNumber: number; tableNumber: number; orders: Order[] }
export interface FinancialTab { tabNumber: number; tableNumber: number; closedTotal: string | null; closedAt: string | null }
export interface Occupancy { occupancyId: string; tableNumber: number; closedAt: string | null; joinUrl?: string; tabs?: FinancialTab[] }
export interface AdministrativeTable { number: number; available: boolean; occupancyId?: string | null }
export type AdministrativeTabStatus = 'OPEN' | 'AWAITING_PAYMENT' | 'PAID' | 'CANCELLED';
export interface AdministrativeTab {
  tabNumber: number;
  tableNumber: number | null;
  occupancyId: string | null;
  closedTotal: number | null;
  status: AdministrativeTabStatus;
}
export interface AdministrativeTabDetail {
  tab: AdministrativeTab;
  items: { name: string; quantity: number; unitPrice: number | null }[];
}
interface AttendanceHour { hour: number; total: number }
export interface AdministrativeReport {
  timeZone: string;
  trafficByHour: AttendanceHour[];
  peak: AttendanceHour | null;
  products: { menuItemId: string; name: string; units: number }[];
  cashEntries: { total: number; entries: { date: string; total: number }[] };
}
export interface MenuCategory {
  categoryId: string;
  name: string;
  description: string | null;
  parentId: string | null;
  symbol: string | null;
  iconId: string | null;
}
export interface MenuSettings {
  description: string | null;
  primaryColor: string | null;
  backgroundColor: string | null;
  logoId: string | null;
  coverId: string | null;
  visibleCategories: string[] | null;
}
export interface Statement {
  tab: FinancialTab;
  items: { name: string; quantity: number; unitPrice: string | null }[];
  payment: { amount: string; paidAt: string; administrator: string } | null;
}

export const money = (amount: string | number | null) => amount === null ? 'Indisponível' :
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(amount));

export const itemStatus: Record<Status, string> = {
  PENDING: 'Na fila', PREPARING: 'Em preparo', PREPARED: 'Pronto', DELIVERED: 'Entregue'
};

export function describeFailure(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) return 'Não foi possível concluir. Tente novamente.';
  const known: Record<string, string> = {
    PHONE_ACTIVE: 'Este telefone já tem um cadastro ativo.',
    TABLE_OCCUPIED: 'Esta mesa já está aberta.',
    OCCUPANCY_CLOSED: 'Este atendimento foi encerrado.',
    ORDERS_PENDING: 'A confirmação de entrega de todos os pedidos ainda está pendente.',
    TOTAL_UNAVAILABLE: 'A comanda antiga não tem um total registrado para baixa.',
    AGE_REQUIREMENT_NOT_MET: 'Pedidos com bebida alcoólica exigem idade mínima de 18 anos.',
    INVALID_REQUEST: 'Confira os dados informados.',
    INVALID_STATUS_TRANSITION: 'A etapa mudou. Atualize a fila e confira o item.',
  };
  if (typeof error.error?.code === 'string' && known[error.error.code]) return known[error.error.code];
  if (error.status === 401) return 'Sua sessão expirou. Entre novamente.';
  if (error.status === 403) return 'Operação indisponível para esta sessão.';
  if (error.status === 404) return 'Registro não encontrado.';
  if (error.status === 503) return 'Serviço indisponível no momento. Tente novamente.';
  return 'Não foi possível concluir. Tente novamente.';
}

@Injectable({ providedIn: 'root' })
export class YourMenuApi {
  private readonly http = inject(HttpClient);
  establishment: Establishment | null = null;

  get slug() { return this.establishment?.slug ?? ''; }
  get ingressKey() { return `mesa-no-ponto.occupancy.${this.slug}`; }
  route(path?: string, id?: string) { return ['/', this.slug, ...(path ? [path] : []), ...(id ? [id] : [])]; }

  resolve(slug: string) {
    return firstValueFrom(this.http.get<Establishment>(`/api/establishments/${encodeURIComponent(slug)}`));
  }

  private base() { return `/api/establishments/${encodeURIComponent(this.slug)}`; }

  private get<T>(path: string) {
    return firstValueFrom(this.http.get<T>(`${this.base()}${path}`));
  }

  private csrf(base: string) { return firstValueFrom(this.http.get<void>(`${base}/csrf`)); }

  private async mutate<T>(method: string, path: string, body?: unknown, refresh = false) {
    const base = this.base();
    await this.csrf(base);
    const result = await firstValueFrom(this.http.request<T>(method, `${base}${path}`, { body }));
    if (refresh) await this.csrf(base);
    return result;
  }

  session(profile: 'CUSTOMER' | 'STAFF' = 'STAFF') { return this.get<Session>(`/session?profile=${profile}`); }
  login(username: string, password: string) {
    return this.mutate<void>('POST', '/login', new HttpParams().set('username', username).set('password', password), true);
  }
  logout(profile: 'CUSTOMER' | 'STAFF') { return this.mutate<void>('POST', `/logout?profile=${profile}`, undefined, true); }
  availability(id: string) { return this.get<{tableNumber: number}>(`/occupancies/${encodeURIComponent(id)}/availability`); }
  join(id: string, phone: string, dateOfBirth: string) {
    return this.mutate<{ tabId: string; tabNumber: number }>('POST', `/occupancies/${id}/customers`,
      { phone, dateOfBirth }, true);
  }
  menu() { return this.get<Product[]>('/menu-items'); }
  inventory() { return this.get<Product[]>('/admin/menu-items'); }
  saveProduct(product: Omit<Product, 'menuItemId' | 'unitPrice'> & {unitPrice: string}, id?: string) {
    return this.mutate<Product>(id ? 'PATCH' : 'POST', id ? `/admin/menu-items/${id}` : '/admin/menu-items', product);
  }
  tab(id: string) { return this.get<Tab>(`/tabs/${id}`); }
  create(tabId: string, items: { menuItemId: string; quantity: number }[]) {
    return this.mutate<Order>('POST', `/tabs/${tabId}/orders`, { items });
  }
  send(id: string) { return this.mutate<Order>('POST', `/orders/${id}/submit`); }
  kitchen() { return this.get<Order[]>('/kitchen/orders'); }
  advance(orderId: string, itemId: string, status: Status) {
    return this.mutate<Order>('PATCH', `/orders/${orderId}/items/${itemId}/status`, { status });
  }
  open(tableNumber: number) { return this.mutate<Occupancy>('POST', '/occupancies', { tableNumber }); }
  occupancy(id: string) { return this.get<Occupancy>(`/occupancies/${id}`); }
  close(id: string) { return this.mutate<Occupancy>('PUT', `/occupancies/${id}/closure`); }
  administrativeTables() { return this.get<AdministrativeTable[]>('/admin/tables'); }
  createTables(quantity: number) { return this.mutate<AdministrativeTable[]>('POST', '/admin/tables', { quantity }); }
  administrativeTabs(page: number, limit: number, number: string, status: string) {
    let params = new HttpParams().set('page', page).set('limit', limit);
    if (number) params = params.set('number', number);
    if (status) params = params.set('status', status);
    return this.get<AdministrativeTab[]>(`/admin/tabs?${params}`);
  }
  administrativeTab(number: number) { return this.get<AdministrativeTabDetail>(`/admin/tabs/${number}/detail`); }
  administrativeReport(from: string, to: string) {
    const params = new HttpParams().set('from', from).set('to', to);
    return this.get<AdministrativeReport>(`/admin/reports?${params}`);
  }
  categories() { return this.get<MenuCategory[]>('/admin/categories'); }
  menuDraft() { return this.get<MenuSettings>('/admin/menu-settings/draft'); }
  saveMenuDraft(settings: MenuSettings) { return this.mutate<MenuSettings>('PUT', '/admin/menu-settings/draft', settings); }
  publishMenu() { return this.mutate<MenuSettings>('PUT', '/admin/menu-settings/published'); }
  publishedMenu() { return this.get<MenuSettings>('/menu-settings'); }
  uploadMenuBranding(kind: 'logo' | 'cover', file: File) {
    const body = new FormData();
    body.append('file', file);
    return this.mutate<{ mediaId: string }>('PUT', `/admin/menu-settings/draft/${kind}`, body);
  }
  menuMedia(id: string) { return `${this.base()}/menu-media/${encodeURIComponent(id)}`; }
  statement(number: string) { return this.get<Statement>(`/admin/tabs/${number}`); }
  settle(number: number) { return this.mutate<Statement>('PUT', `/admin/tabs/${number}/payment`); }
}

export const enterEstablishment: CanActivateFn = async route => {
  const api = inject(YourMenuApi);
  const router = inject(Router);
  try {
    api.establishment = await api.resolve(route.paramMap.get('slug')!);
    return true;
  } catch {
    api.establishment = null;
    return router.createUrlTree(['/_indisponivel']);
  }
};

export const guard: CanActivateFn = async (route: ActivatedRouteSnapshot) => {
  const api = inject(YourMenuApi);
  const router = inject(Router);
  const role = route.data['role'] as Role;
  const ingress = localStorage.getItem(api.ingressKey);
  const staffLogin = router.createUrlTree(api.route('equipe'), {
    queryParams: role === 'ADMIN' && route.routeConfig?.path ? { painel: route.routeConfig.path } : {},
  });
  try {
    const session = await api.session(role === 'CUSTOMER' ? 'CUSTOMER' : 'STAFF');
    if (session.role === role && session.slug === api.slug) return true;
  } catch {
    return role === 'CUSTOMER' && ingress ? router.createUrlTree(api.route('mesa', ingress)) : staffLogin;
  }
  return staffLogin;
};
