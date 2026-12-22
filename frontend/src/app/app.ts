import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs/operators';
import { describeFailure, YourMenuApi } from './yourmenu-api';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly change = inject(ChangeDetectorRef);
  readonly api = inject(YourMenuApi);
  private readonly router = inject(Router);
  readonly activePage = toSignal(this.router.events.pipe(
    filter(event => event instanceof NavigationEnd),
    map(event => event.urlAfterRedirects)
  ), { initialValue: '' });
  error = '';

  constructor() {
    const strategy = this.router.routeReuseStrategy;
    const reuse = strategy.shouldReuseRoute.bind(strategy);
    strategy.shouldReuseRoute = (future, current) => {
      const slug = (route: typeof future) => route.pathFromRoot.find(part => part.paramMap.has('slug'))?.paramMap.get('slug');
      return slug(future) === slug(current) && reuse(future, current);
    };
  }

  page() {
    return this.activePage().split('?')[0].split('/')[2] ?? '';
  }

  async logout() {
    try {
      const customer = ['cardapio', 'comanda'].includes(this.page());
      await this.api.logout(customer ? 'CUSTOMER' : 'STAFF');
      this.error = '';
      const ingress = localStorage.getItem(this.api.ingressKey);
      await this.router.navigate(customer ? (ingress ? this.api.route('mesa', ingress) : this.api.route()) : this.api.route('equipe'));
    } catch (failure) {
      this.error = describeFailure(failure);
    } finally {
      this.change.markForCheck();
    }
  }
}
