import { Component, computed, signal } from '@angular/core';

const categories = [
  { id: 'pratos', name: 'Pratos' },
  { id: 'bebidas', name: 'Bebidas' },
  { id: 'sobremesas', name: 'Sobremesas' }
] as const;

type Category = (typeof categories)[number]['id'];

const catalog = [
  { id: 1, category: 'pratos', name: 'Hambúrguer da casa', description: 'Pão brioche, queijo e cebola caramelizada.', cents: 3200 },
  { id: 2, category: 'pratos', name: 'Risoto de cogumelos', description: 'Arroz arbóreo, cogumelos e parmesão.', cents: 3900 },
  { id: 3, category: 'bebidas', name: 'Limonada da casa', description: 'Limão fresco e hortelã.', cents: 1200 },
  { id: 4, category: 'bebidas', name: 'Chá gelado', description: 'Chá preto com pêssego.', cents: 1000 },
  { id: 5, category: 'sobremesas', name: 'Brownie quente', description: 'Chocolate meio amargo e sorvete de baunilha.', cents: 1800 },
  { id: 6, category: 'sobremesas', name: 'Pudim da casa', description: 'Leite condensado com calda de caramelo.', cents: 1400 },
] satisfies { id: number; category: Category; name: string; description: string; cents: number }[];

const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

@Component({
  selector: 'app-menu-demo',
  template: `
    <div class="phone">
      <div class="phone-head">
        <small>Cardápio de exemplo · Mesa 12</small>
        <h3>Bistrô da Esquina</h3>
      </div>
      <fieldset>
        <legend class="sr-only">Categoria do cardápio</legend>
        <div class="categories">
          @for (group of categories; track group.id) {
            <input class="sr-only" type="radio" name="categoria-demo" [id]="'demo-' + group.id"
                   [checked]="category() === group.id" (change)="category.set(group.id)">
            <label [for]="'demo-' + group.id">{{ group.name }}</label>
          }
        </div>
        <ul class="items">
          @for (item of visibleItems(); track item.id) {
            <li class="item">
              <strong>{{ item.name }}</strong>
              <p>{{ item.description }}</p>
              <div class="item-actions">
                <b>{{ formatPrice(item.cents) }}</b>
                <button type="button" [attr.aria-label]="'Adicionar ' + item.name"
                        (click)="add(item.id)">Adicionar</button>
              </div>
            </li>
          }
        </ul>
      </fieldset>
      <div class="order" aria-labelledby="pedido-titulo">
        <h3 id="pedido-titulo">Seu pedido</h3>
        <p aria-live="polite">
          @if (quantity()) {
            {{ quantity() }} {{ quantity() === 1 ? 'item' : 'itens' }} · Total {{ formatPrice(total()) }}
          } @else {
            Nenhum item adicionado.
          }
        </p>
        @if (lines().length) {
          <ul>
            @for (line of lines(); track line.id) {
              <li>{{ line.quantity }} × {{ line.name }}</li>
            }
          </ul>
        }
        <button class="send" type="button" [disabled]="!quantity()" (click)="send()">Enviar pedido de teste</button>
        <p id="pedido-status" role="status">{{ confirmation() }}</p>
      </div>
    </div>
  `,
  styles: `
.phone { width: min(100%, 385px); margin-inline: auto; border: 8px solid var(--vinho); border-radius: 30px; overflow: hidden; background: #fffbf6; box-shadow: 0 18px 38px #680c2920; }
.phone-head { background: var(--vinho); color: white; padding: 20px 17px; }
.phone-head small { color: #ffdbce; }
.phone-head h3 { margin-top: 6px; }
fieldset { border: 0; margin: 0; padding: 13px 12px 17px; min-width: 0; }
.sr-only { position: absolute; width: 1px; height: 1px; padding: 0; overflow: hidden; clip-path: inset(50%); }
label { display: inline-block; cursor: pointer; padding: 7px 9px; margin-bottom: 10px; border-radius: 100px; background: #f7e9df; font-size: .85rem; font-weight: 700; }
input:checked + label { background: var(--vinho); color: white; }
input:focus-visible + label { outline: 3px solid #176746; outline-offset: 2px; }
.item { padding: 11px 8px; border-top: 1px solid var(--borda); }
.item p { font-size: .85rem; margin-block: 3px; }
.item b { color: var(--vinho); }
.item button, .send { font: inherit; cursor: pointer; border: 0; border-radius: 8px; padding: 7px 10px; }
.item button { float: right; background: #f7e9df; color: var(--vinho); font-weight: 700; }
.order { border-top: 1px solid var(--borda); padding: 14px 18px 18px; }
.order ul { padding-left: 18px; margin-block: 8px; }
.order p { font-size: .9rem; }
.send { width: 100%; margin-top: 10px; background: var(--vinho); color: white; font-weight: 750; }
.send:disabled { opacity: .65; cursor: default; }
#pedido-status { margin-top: 8px; color: #176746; font-weight: 700; }
#pedido-status:empty { margin: 0; }

.phone h3, .phone p { margin-block: 0 4px; }
.categories { display: flex; flex-wrap: wrap; gap: 5px; }
.items { margin: 0; }
.item { display: block; border-bottom: 0; }
.item button { float: none; }
.item-actions { display: flex; align-items: center; justify-content: space-between; gap: 8px; }

  `
})
export class MenuDemo {
  protected readonly categories = categories;
  protected readonly category = signal<Category>('pratos');
  protected readonly visibleItems = computed(() => catalog.filter(item => item.category === this.category()));
  private readonly quantities = signal<Record<number, number>>({});
  protected readonly confirmation = signal('');
  protected readonly lines = computed(() => {
    const quantities = this.quantities();
    return catalog.filter(item => quantities[item.id]).map(item => ({ ...item, quantity: quantities[item.id] }));
  });
  protected readonly quantity = computed(() => this.lines().reduce((sum, line) => sum + line.quantity, 0));
  protected readonly total = computed(() => this.lines().reduce((sum, line) => sum + line.quantity * line.cents, 0));

  protected formatPrice(cents: number): string {
    return currency.format(cents / 100);
  }

  protected add(id: number): void {
    this.quantities.update(quantities => ({ ...quantities, [id]: (quantities[id] ?? 0) + 1 }));
    this.confirmation.set('');
  }

  protected send(): void {
    if (!this.quantity()) return;

    this.quantities.set({});
    this.confirmation.set('Pedido da mesa 12 enviado à cozinha na simulação.');
  }
}
