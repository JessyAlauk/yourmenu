import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { describe, expect, it, vi } from 'vitest';
import { routes } from './app.routes';
import { YourMenuApi } from './yourmenu-api';

describe('Rotas por estabelecimento', () => {
  it('abre o site institucional independentemente da sessão', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter(routes)] });
    const harness = await RouterTestingHarness.create('/');
    expect(harness.routeNativeElement?.textContent).toContain('Mesa no Ponto');
    expect(harness.routeNativeElement?.querySelector('a[href^="/demo/painel"]')).toBeNull();
  });

  it.each(['/demo/painel', '/demo/painel/mesas'])('retira o painel público em %s', async path => {
    TestBed.configureTestingModule({ providers: [provideRouter(routes)] });
    await RouterTestingHarness.create(path);
    expect(TestBed.inject(Router).url).toBe('/_indisponivel');
  });

  it('recusa uma sessão administrativa de outro estabelecimento', async () => {
    const api = {
      slug: 'test-a',
      ingressKey: 'ingress-test-a',
      resolve: vi.fn().mockResolvedValue({ slug: 'test-a', name: 'A' }),
      session: vi.fn().mockResolvedValue({ slug: 'test-b', role: 'ADMIN' }),
      route: (...paths: string[]) => ['/test-a', ...paths],
    };
    TestBed.configureTestingModule({ providers: [provideRouter(routes), { provide: YourMenuApi, useValue: api }] });
    await RouterTestingHarness.create('/test-a/admin');
    expect(TestBed.inject(Router).url).toBe('/test-a/equipe?painel=inicio');
  });

  it('abre o layout administrativo com sessão válida e troca somente o conteúdo da seção', async () => {
    const api = {
      slug: 'test-a',
      ingressKey: 'ingress-test-a',
      resolve: vi.fn().mockResolvedValue({ slug: 'test-a', name: 'Restaurante de teste' }),
      session: vi.fn().mockResolvedValue({ slug: 'test-a', role: 'ADMIN' }),
      administrativeTables: vi.fn().mockResolvedValue([{ number: 7, available: true }]),
      route: (...paths: string[]) => ['/test-a', ...paths],
    };
    TestBed.configureTestingModule({ providers: [provideRouter(routes), { provide: YourMenuApi, useValue: api }] });
    const harness = await RouterTestingHarness.create('/test-a/admin');
    expect(TestBed.inject(Router).url).toBe('/test-a/admin/inicio');
    expect(harness.routeNativeElement?.querySelector('[aria-label="Menu administrativo"]')).not.toBeNull();
    await harness.navigateByUrl('/test-a/admin/mesas');
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toBe('Mesas');
    expect(harness.routeNativeElement?.textContent).not.toContain('Relatórios');
    expect(api.administrativeTables).toHaveBeenCalled();
  });

  it('abre diretamente o ingresso de mesa dentro do slug resolvido', async () => {
    const api = {
      resolve: vi.fn().mockResolvedValue({ slug: 'test-a', name: 'A' }),
      availability: vi.fn().mockResolvedValue({ tableNumber: 7 }),
    };
    TestBed.configureTestingModule({ providers: [provideRouter(routes), { provide: YourMenuApi, useValue: api }] });
    await RouterTestingHarness.create('/test-a/mesa/codigo-teste');
    expect(TestBed.inject(Router).url).toBe('/test-a/mesa/codigo-teste');
    expect(api.resolve).toHaveBeenCalledWith('test-a');
    expect(api.availability).toHaveBeenCalledWith('codigo-teste');
  });

  it('mostra indisponibilidade para um estabelecimento desconhecido', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter(routes), {
      provide: YourMenuApi, useValue: { resolve: vi.fn().mockRejectedValue({ status: 404 }) }
    }] });
    await RouterTestingHarness.create('/desconhecido/admin');
    expect(TestBed.inject(Router).url).toBe('/_indisponivel');
  });
});

it('preserva a composição dos segmentos operacionais e o contexto de cada rota', () => {
  const establishment = routes.find(route => route.path === ':slug')!;
  expect(establishment.canActivate).toHaveLength(1);
  for (const [path, data] of [
    ['cardapio', { role: 'CUSTOMER', page: 'menu' }],
    ['comanda', { role: 'CUSTOMER', page: 'tab' }],
    ['admin', { role: 'ADMIN' }],
  ] as const) {
    const route = establishment.children?.find(child => child.path === path);
    expect(route?.data).toEqual(data);
    expect(path === 'admin' ? route?.canActivateChild : route?.canActivate).toHaveLength(1);
  }
});
