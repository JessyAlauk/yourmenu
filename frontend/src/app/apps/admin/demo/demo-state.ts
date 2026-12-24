import { Injectable, computed, signal } from '@angular/core';
import { categoriasIniciais, clientesIniciais, comandasIniciais, configuracaoInicial, itensIniciais, mesasIniciais } from './demo-fixtures';
import { Categoria, Cliente, Comanda, ConfiguracaoCardapio, ItemCatalogo, Status, dataLocal, dataValida } from './demo-model';

@Injectable()
export class DemoState {
  private readonly tableState = signal(mesasIniciais.map(mesa => ({ ...mesa })));
  private readonly commandState = signal(comandasIniciais.map(comanda => ({ ...comanda })));
  private readonly clientState = signal(clientesIniciais.map(cliente => ({ ...cliente })));
  private readonly categoryState = signal(categoriasIniciais.map(categoria => ({ ...categoria })));
  private readonly itemState = signal(itensIniciais.map(item => ({ ...item })));
  readonly mesas = this.tableState.asReadonly();
  readonly comandas = this.commandState.asReadonly();
  readonly categorias = this.categoryState.asReadonly();
  readonly itens = this.itemState.asReadonly();
  readonly rascunho = signal<ConfiguracaoCardapio>({ ...configuracaoInicial });
  readonly publicado = signal<ConfiguracaoCardapio>({ ...configuracaoInicial });
  readonly elegiveis = computed(() => this.comandas().filter(comanda =>
    comanda.status === 'Aberta' && comanda.numeroMesa === undefined && Boolean(this.cliente(comanda.telefoneCliente))));
  private nextTable = 7;
  private nextCommand = 104;
  private nextCategory = 4;
  private nextItem = 4;

  cadastrarMesas(quantidade: number) {
    if (!Number.isInteger(quantidade) || quantidade < 1 || quantidade > 200) throw new Error('Informe uma quantidade inteira entre 1 e 200.');
    const novas = Array.from({ length: quantidade }, () => ({ numero: this.nextTable++, emUso: false }));
    this.tableState.update(mesas => [...mesas, ...novas]);
    return novas;
  }

  excluirMesa(numero: number) {
    if (!this.mesas().some(mesa => mesa.numero === numero && !mesa.emUso)) throw new Error('A mesa precisa estar disponível.');
    this.tableState.update(mesas => mesas.filter(mesa => mesa.numero !== numero));
  }

  cliente(telefone: string) { return this.clientState().find(cliente => cliente.telefone === telefone); }

  abrirComanda(dados: Cliente) {
    const telefone = dados.telefone.trim().replace(/^\+|[\s().-]/g, '');
    if (!/^\d{10,15}$/.test(telefone)) throw new Error('Informe um telefone válido com DDD.');
    if (!dataValida(dados.nascimento) || dados.nascimento > dataLocal()) throw new Error('Informe uma data de nascimento válida, até hoje.');
    if (dados.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(dados.email)) throw new Error('Informe um e-mail válido.');
    const anterior = this.cliente(telefone);
    if (anterior && anterior.nascimento !== dados.nascimento) throw new Error('A data de nascimento não corresponde ao cadastro desse telefone.');
    const cliente = { ...dados, telefone, nome: dados.nome?.trim() || anterior?.nome,
      sobrenome: dados.sobrenome?.trim() || anterior?.sobrenome, email: dados.email?.trim() || anterior?.email };
    this.clientState.update(clientes => [...clientes.filter(item => item.telefone !== telefone), cliente]);
    const comanda: Comanda = { numero: this.nextCommand++, telefoneCliente: telefone, status: 'Aberta', itens: [], entregaPendente: false };
    this.commandState.update(comandas => [...comandas, comanda]);
    return comanda;
  }

  vincular(numeroMesa: number, numero: number) {
    if (!this.mesas().some(mesa => mesa.numero === numeroMesa) || !this.elegiveis().some(comanda => comanda.numero === numero)) {
      throw new Error('Selecione uma mesa e uma comanda aberta disponível.');
    }
    this.atualizarComanda(numero, { numeroMesa });
    this.tableState.update(mesas => mesas.map(mesa => mesa.numero === numeroMesa ? { ...mesa, emUso: true } : mesa));
  }

  abertas(numeroMesa: number) {
    return this.comandas().filter(comanda => comanda.numeroMesa === numeroMesa && comanda.status === 'Aberta');
  }

  filtrarComandas(numero: string, status: Status | '') {
    return this.comandas().filter(comanda => (!numero.trim() || String(comanda.numero) === numero.trim()) && (!status || status === comanda.status));
  }

  entregar(numero: number) {
    this.validarStatus(numero, 'Aberta');
    this.atualizarComanda(numero, { entregaPendente: false });
  }

  fecharMesa(numero: number) {
    if (!this.mesas().some(mesa => mesa.numero === numero && mesa.emUso)) throw new Error('A mesa precisa estar em uso.');
    const abertas = this.abertas(numero);
    if (abertas.some(comanda => comanda.entregaPendente)) throw new Error('Conclua a entrega antes de fechar o atendimento.');
    this.commandState.update(comandas => comandas.map(comanda => abertas.includes(comanda) ? { ...comanda, status: 'Aguardando baixa' } : comanda));
    this.tableState.update(mesas => mesas.map(mesa => mesa.numero === numero ? { ...mesa, emUso: false } : mesa));
    return abertas;
  }

  cancelar(numero: number) {
    this.validarStatus(numero, 'Aberta');
    this.atualizarComanda(numero, { status: 'Cancelada' });
  }

  baixar(numero: number, confirmado: boolean) {
    this.validarStatus(numero, 'Aguardando baixa');
    if (!confirmado) throw new Error('Confirme o recebimento integral do pagamento.');
    this.atualizarComanda(numero, { status: 'Paga' });
  }

  salvarCategoria(dados: Omit<Categoria, 'id'>, id?: number) {
    const nome = dados.nome.trim();
    if (!nome || this.categorias().some(categoria => categoria.id !== id && categoria.nome.toLowerCase() === nome.toLowerCase())) {
      throw new Error('Informe um nome de categoria diferente dos existentes.');
    }
    const pai = this.categorias().find(categoria => categoria.id === dados.parentId);
    if (dados.parentId && (!pai || pai.parentId || pai.id === id || this.categorias().some(categoria => categoria.parentId === id && id))) {
      throw new Error('Escolha uma categoria principal válida.');
    }
    const registro = { ...dados, nome, id: id ?? this.nextCategory++ };
    this.categoryState.update(categorias => id ? categorias.map(categoria => categoria.id === id ? registro : categoria) : [...categorias, registro]);
    if (!id) this.rascunho.update(config => ({ ...config, categoriasVisiveis: [...config.categoriasVisiveis, registro.id] }));
    return registro;
  }

  excluirCategoria(id: number) {
    if (this.categorias().some(categoria => categoria.parentId === id) || this.itens().some(item => item.categoriaId === id)) {
      throw new Error('Mova os itens e subcategorias antes de excluir a categoria.');
    }
    this.categoryState.update(categorias => categorias.filter(categoria => categoria.id !== id));
    for (const config of [this.rascunho, this.publicado]) {
      config.update(valor => ({ ...valor, categoriasVisiveis: valor.categoriasVisiveis.filter(categoria => categoria !== id) }));
    }
  }

  salvarItem(dados: Omit<ItemCatalogo, 'id'>, id?: number) {
    const nome = dados.nome.trim();
    if (!nome || !this.categorias().some(categoria => categoria.id === dados.categoriaId) ||
        !Number.isSafeInteger(dados.precoCentavos) || dados.precoCentavos < 1) throw new Error('Informe nome, categoria e preço válido.');
    const registro = { ...dados, nome, id: id ?? this.nextItem++, foto: dados.foto ?? this.itens().find(item => item.id === id)?.foto };
    this.itemState.update(itens => id ? itens.map(item => item.id === id ? registro : item) : [...itens, registro]);
    return registro;
  }

  excluirItem(id: number) { this.itemState.update(itens => itens.filter(item => item.id !== id)); }

  publicar() {
    const config = this.rascunho();
    this.publicado.set({ ...config, categoriasVisiveis: [...config.categoriasVisiveis] });
  }

  private atualizarComanda(numero: number, alteracao: Partial<Comanda>) {
    this.commandState.update(comandas => comandas.map(comanda => comanda.numero === numero ? { ...comanda, ...alteracao } : comanda));
  }

  private validarStatus(numero: number, status: Status) {
    if (!this.comandas().some(comanda => comanda.numero === numero && comanda.status === status)) throw new Error('A comanda não está no estado necessário para esta ação.');
  }
}
