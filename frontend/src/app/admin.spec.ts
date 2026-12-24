import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { Admin } from './apps/admin/admin';
import { YourMenuApi } from './yourmenu-api';

describe('Administração', () => {
  it('exibe o erro de permissão ao consultar uma comanda', async () => {
    const navigate = vi.fn();
    const api = {
      administrativeTables: vi.fn().mockResolvedValue([{ number: 7, available: false }]),
      administrativeTabs: vi.fn().mockResolvedValue([{ tabNumber: 12, tableNumber: 7, status: 'AWAITING_PAYMENT' }]),
      inventory: vi.fn().mockResolvedValue([]),
      statement: vi.fn().mockRejectedValue(new HttpErrorResponse({ status: 403 })),
    };
    TestBed.configureTestingModule({ providers: [
      { provide: YourMenuApi, useValue: api },
      { provide: Router, useValue: { navigate } },
      { provide: ActivatedRoute, useValue: { snapshot: { data: { section: 'comandas' } } } },
    ] });
    const fixture = TestBed.createComponent(Admin);
    fixture.detectChanges();
    await vi.waitFor(() => expect(fixture.componentInstance.busy).toBe(false));
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Comanda 12 · Mesa 7');
    fixture.componentInstance.tabNumber.setValue('12');
    await fixture.componentInstance.find();
    fixture.detectChanges();
    expect(api.statement).toHaveBeenCalledWith('12');
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('Operação indisponível');
    expect(fixture.componentInstance.statement).toBeNull();
    expect(navigate).not.toHaveBeenCalled();
  });
});
