import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DemoState } from './demo-state';
import { DemoMenuPreview } from './demo-menu-preview';
import { DemoNotices } from './demo-notices';
import { carregarImagem } from './demo-image';

@Component({ templateUrl: './demo-customization.html', imports: [ReactiveFormsModule, DemoMenuPreview] })
export class DemoCustomization {
  readonly state = inject(DemoState);
  private readonly notices = inject(DemoNotices);
  readonly publicado = signal(false);
  readonly carregando = signal(0);
  private readonly versoes = { logo: 0, capa: 0 };
  readonly form = new FormGroup({
    descricao: new FormControl(this.state.rascunho().descricao, { nonNullable: true }),
    corPrincipal: new FormControl(this.state.rascunho().corPrincipal, { nonNullable: true }),
    corFundo: new FormControl(this.state.rascunho().corFundo, { nonNullable: true })
  });
  constructor() {
    const destroy = inject(DestroyRef);
    destroy.onDestroy(() => { this.versoes.logo++; this.versoes.capa++; });
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(values => this.state.rascunho.update(config => ({ ...config, ...values })));
  }
  alternarCategoria(id: number, marcada: boolean) {
    this.state.rascunho.update(config => ({ ...config, categoriasVisiveis: marcada ?
      [...new Set([...config.categoriasVisiveis, id])] : config.categoriasVisiveis.filter(categoria => categoria !== id) }));
  }
  async imagem(event: Event, campo: 'logo' | 'capa') {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const versao = ++this.versoes[campo];
    this.carregando.update(valor => valor + 1);
    try {
      const url = await carregarImagem(file);
      if (this.versoes[campo] === versao) this.state.rascunho.update(config => ({ ...config, [campo]: url }));
    } catch (error) {
      if (this.versoes[campo] === versao) this.notices.falha(error);
    } finally { this.carregando.update(valor => valor - 1); input.value = ''; }
  }
  publicar() {
    if (this.carregando()) return;
    this.state.publicar();
    this.publicado.set(true);
    this.notices.mostrar('Cardápio publicado no protótipo.');
  }
}
