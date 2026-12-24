import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { describeFailure, YourMenuApi } from '../../yourmenu-api';
import { DemoShell } from './demo/demo-shell';

@Component({
  imports: [DemoShell],
  template: `
    <demo-shell [establishment]="api.establishment?.name ?? ''" [logoutError]="error"
      [loggingOut]="loggingOut" (sair)="logout()" />
  `
})
export class AdminShell {
  protected readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  private readonly change = inject(ChangeDetectorRef);
  protected error = '';
  protected loggingOut = false;

  protected async logout() {
    this.loggingOut = true;
    this.error = '';
    try {
      await this.api.logout('STAFF');
      await this.router.navigate(this.api.route('equipe'));
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.loggingOut = false;
      this.change.markForCheck();
    }
  }
}
