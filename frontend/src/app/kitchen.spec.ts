import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { Kitchen } from './kitchen';
import { YourMenuApi } from './yourmenu-api';

describe('Fila da cozinha', () => {
  it('encaminha para o login quando a sessão foi revogada', async () => {
    const navigate = vi.fn().mockResolvedValue(true);
    TestBed.configureTestingModule({ providers: [
      { provide: YourMenuApi, useValue: { route: (...path: string[]) => ['/test-a', ...path], kitchen: vi.fn().mockRejectedValue({ status: 401 }) } },
      { provide: Router, useValue: { navigate } }
    ] });
    const fixture = TestBed.createComponent(Kitchen);
    await fixture.componentInstance.refresh();
    expect(navigate).toHaveBeenCalledWith(['/test-a', 'equipe']);
    expect(fixture.componentInstance.orders).toEqual([]);
    expect(fixture.componentInstance.loading).toBe(false);
  });
});
