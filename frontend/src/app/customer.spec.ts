import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { JoinCustomer } from './apps/shared/customer';
import { YourMenuApi } from './yourmenu-api';

describe('Cadastro temporário', () => {
  it('exibe o conflito e permanece no formulário', async () => {
    const navigate = vi.fn();
    TestBed.configureTestingModule({ providers: [
      { provide: YourMenuApi, useValue: { availability: vi.fn().mockResolvedValue({ tableNumber: 7 }), join: vi.fn().mockRejectedValue({ status: 409 }) } },
      { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => 'ocupacao' } } } },
      { provide: Router, useValue: { navigate } }
    ] });
    const fixture = TestBed.createComponent(JoinCustomer);
    fixture.componentInstance.form.setValue({ phone: '+5511912345678', birth: '1990-06-04' });
    await fixture.componentInstance.join();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent.trim()).not.toBe('');
    expect(navigate).not.toHaveBeenCalled();
  });
});
