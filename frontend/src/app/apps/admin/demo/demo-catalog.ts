import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Categoria, ItemCatalogo, dinheiro } from './demo-model';
import { DemoState } from './demo-state';
import { DemoNotices } from './demo-notices';
import { DemoDialog } from './demo-dialog';
import { carregarImagem } from './demo-image';

@Component({ templateUrl: './demo-catalog.html', imports: [ReactiveFormsModule, DemoDialog] })
export class DemoCatalog {
  readonly state = inject(DemoState);
  private notices = inject(DemoNotices);
  readonly area = signal<'categorias' | 'itens'>('categorias');
  readonly cadastro = signal(false);
  readonly id = signal<number | undefined>(undefined);
  readonly exclusao = signal<{ id: number; nome: string } | null>(null);
  readonly icone = signal<Categoria['icone']>(undefined);
  readonly foto = signal<string | undefined>(undefined);
  readonly carregando = signal(false);
  private selection = 0;
  readonly dinheiro = dinheiro;
  readonly simbolos = [
    ['🥗', 'Salada'], ['🍽️', 'Prato'], ['🥤', 'Bebida'], ['🍰', 'Sobremesa'], ['🍔', 'Hambúrguer'],
    ['🍕', 'Pizza'], ['☕', 'Café'], ['🍺', 'Cerveja'], ['🍦', 'Sorvete']
  ];
  readonly categoria = new FormGroup({
    nome: new FormControl('', { nonNullable: true }), descricao: new FormControl('', { nonNullable: true }),
    parentId: new FormControl<number | null>(null)
  });
  readonly item = new FormGroup({
    nome: new FormControl('', { nonNullable: true }), descricao: new FormControl('', { nonNullable: true }),
    categoriaId: new FormControl<number | null>(null), preco: new FormControl<number | null>(null)
  });
  escolher(area: 'categorias' | 'itens') {
    this.area.set(area);
    this.consultar();
  }
  consultar() { this.cancelarLeitura(); this.cadastro.set(false); this.id.set(undefined); }
  editarCategoria(item?: Categoria) {
    this.cancelarLeitura();
    this.categoria.reset({ nome: item?.nome ?? '', descricao: item?.descricao ?? '', parentId: item?.parentId ?? null });
    this.icone.set(item?.icone);
    this.id.set(item?.id);
    this.cadastro.set(true);
  }
  editarItem(item?: ItemCatalogo) {
    this.cancelarLeitura();
    this.item.reset({ nome: item?.nome ?? '', descricao: item?.descricao ?? '', categoriaId: item?.categoriaId ?? null,
      preco: item ? item.precoCentavos / 100 : null });
    this.foto.set(item?.foto);
    this.id.set(item?.id);
    this.cadastro.set(true);
  }
  caminho(categoria: Categoria) {
    const pai = this.state.categorias().find(item => item.id === categoria.parentId);
    return pai ? pai.nome + ' › ' + categoria.nome : categoria.nome;
  }
  escolherSimbolo(valor?: string) {
    this.cancelarLeitura();
    this.icone.set(valor ? { tipo: 'simbolo', valor } : undefined);
  }
  async imagem(event: Event, icone: boolean) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const generation = ++this.selection;
    this.carregando.set(true);
    try {
      const valor = await carregarImagem(file, icone);
      if (generation !== this.selection) return;
      if (icone) this.icone.set({ tipo: 'imagem', valor }); else this.foto.set(valor);
    } catch (error) {
      if (generation === this.selection) this.notices.falha(error);
    } finally {
      input.value = '';
      if (generation === this.selection) this.carregando.set(false);
    }
  }
  salvarCategoria() {
    if (this.carregando()) return;
    try {
      const { nome, descricao, parentId } = this.categoria.getRawValue();
      const id = this.id();
      this.state.salvarCategoria({ nome, descricao: descricao.trim(), parentId: parentId ?? undefined, icone: this.icone() }, id);
      this.consultar();
      this.notices.mostrar(id ? 'Categoria alterada.' : 'Categoria cadastrada.');
    } catch (error) { this.notices.falha(error); }
  }
  salvarItem() {
    if (this.carregando()) return;
    try {
      const { nome, descricao, categoriaId, preco } = this.item.getRawValue();
      const id = this.id();
      this.state.salvarItem({ nome, descricao: descricao.trim(), categoriaId: categoriaId ?? 0, precoCentavos: Math.round((preco ?? 0) * 100), foto: this.foto() }, id);
      this.consultar();
      this.notices.mostrar(id ? 'Item alterado.' : 'Item cadastrado.');
    } catch (error) { this.notices.falha(error); }
  }
  excluir(id: number) {
    try {
      if (this.area() === 'categorias') this.state.excluirCategoria(id); else this.state.excluirItem(id);
      this.exclusao.set(null);
      this.notices.mostrar('Registro excluído.');
    } catch (error) { this.notices.falha(error); }
  }
  private cancelarLeitura() { this.selection++; this.carregando.set(false); }
}
