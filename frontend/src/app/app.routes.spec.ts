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
    expect(TestBed.inject(Router).url).toBe('/test-a/equipe');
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
