import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { Admin } from './admin';
import { YourMenuApi } from './yourmenu-api';

describe('Administração', () => {
  it('exibe o erro de permissão ao consultar uma comanda', async () => {
    const navigate = vi.fn();
    TestBed.configureTestingModule({ providers: [
      { provide: YourMenuApi, useValue: { inventory: vi.fn().mockResolvedValue([]), statement: vi.fn().mockRejectedValue({ status: 403 }) } },
      { provide: Router, useValue: { navigate } }
    ] });
    const fixture = TestBed.createComponent(Admin);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.componentInstance.tabNumber.setValue('12');
    await fixture.componentInstance.find();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent.trim()).not.toBe('');
    expect(fixture.componentInstance.statement).toBeNull();
    expect(navigate).not.toHaveBeenCalled();
  });
});
