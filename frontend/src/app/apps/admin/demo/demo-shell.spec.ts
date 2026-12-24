import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { describe, expect, it } from 'vitest';
import { demoRoutes } from './demo.routes';
import { DemoMenuPreview } from './demo-menu-preview';
import { DemoState } from './demo-state';

describe('Painel demonstrativo', () => {
  it('TU-01 abre sem API operacional, preserva rota e navegação ao recolher', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter([{ path: 'demo/painel', children: demoRoutes }])] });
    const harness = await RouterTestingHarness.create('/demo/painel');
    const router = TestBed.inject(Router);
    expect(router.url).toBe('/demo/painel/inicio');
    await harness.navigateByUrl('/demo/painel/mesas');
    const root = harness.routeNativeElement!;
    const toggle = root.querySelector<HTMLButtonElement>('button[aria-controls="demo-nav"]')!;
    const current = toggle.getAttribute('aria-expanded');
    toggle.click();
    harness.detectChanges();
    expect(toggle.getAttribute('aria-expanded')).not.toBe(current);
    expect(router.url).toBe('/demo/painel/mesas');
    expect(root.querySelector('[aria-current="page"]')?.getAttribute('aria-label')).toBe('Mesas');
  });

  it('TU-06 omite subcategoria publicada quando o pai fica invisível', () => {
    TestBed.configureTestingModule({ providers: [DemoState] });
    const state = TestBed.inject(DemoState);
    const filha = state.salvarCategoria({ nome: 'Saladas', parentId: 1 });
    state.publicar();
    const fixture = TestBed.createComponent(DemoMenuPreview);
    fixture.componentRef.setInput('publicado', true);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Saladas');
    state.rascunho.update(config => ({ ...config, categoriasVisiveis: [2, filha.id] }));
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Saladas');
    state.publicar();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Saladas');
  });
});
