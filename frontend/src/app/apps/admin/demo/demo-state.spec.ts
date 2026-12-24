import { beforeEach, describe, expect, it } from 'vitest';
import { DemoState } from './demo-state';

const cliente = { telefone: '(11) 99999-9999', nascimento: '1990-01-01' };
let state: DemoState;
beforeEach(() => { state = new DemoState(); });

describe('Estado do painel demonstrativo', () => {
  it('TU-02 numera em sequência, preserva históricos e rejeita operações inválidas', () => {
    for (const quantidade of [0, 2.5, 201, NaN]) {
      expect(() => state.cadastrarMesas(quantidade)).toThrow();
    }
    expect(state.cadastrarMesas(1).map(mesa => mesa.numero)).toEqual([7]);
    state.excluirMesa(7);
    expect(state.cadastrarMesas(3).map(mesa => mesa.numero)).toEqual([8, 9, 10]);
    expect(() => state.excluirMesa(2)).toThrow();
    state.excluirMesa(3);
    expect(state.filtrarComandas('103', '')[0]?.numeroMesa).toBe(3);
  });

  it('TU-03 vincula múltiplas comandas e verifica entrega antes do fechamento', () => {
    const primeira = state.abrirComanda(cliente);
    const segunda = state.abrirComanda(cliente);
    expect(state.mesas().find(mesa => mesa.numero === 5)?.emUso).toBe(true);
    expect(state.mesas().find(mesa => mesa.numero === 1)?.emUso).toBe(false);
    state.vincular(1, primeira.numero);
    expect(() => state.vincular(5, primeira.numero)).toThrow();
    state.vincular(1, segunda.numero);
    expect(state.abertas(1)).toHaveLength(2);
    expect(state.mesas().find(mesa => mesa.numero === 1)?.emUso).toBe(true);
    expect(() => state.fecharMesa(5)).toThrow(/entrega/);
    state.entregar(102);
    expect(state.fecharMesa(5)[0]?.itens[0]?.precoCentavos).toBe(2400);
    expect(state.filtrarComandas('102', 'Aguardando baixa')).toHaveLength(1);
    expect(state.mesas().find(mesa => mesa.numero === 5)?.emUso).toBe(false);
  });

  it('TU-04 gerencia descrição e ícone e preserva foto ao editar item', () => {
    const categoria = state.salvarCategoria({ nome: 'Sobremesas', descricao: 'Doces', icone: { tipo: 'simbolo', valor: '🍰' } });
    const item = state.salvarItem({ nome: 'Bolo', categoriaId: categoria.id, precoCentavos: 1200, foto: 'foto' });
    expect(state.categorias().find(registro => registro.id === categoria.id)).toMatchObject({ descricao: 'Doces', icone: { valor: '🍰' } });
    expect(state.salvarItem({ nome: 'Bolo de maçã', categoriaId: categoria.id, precoCentavos: 1400 }, item.id).foto).toBe('foto');
    expect(() => state.salvarItem({ nome: 'Bolo', categoriaId: categoria.id, precoCentavos: 0 })).toThrow();
    state.excluirItem(item.id);
    state.excluirCategoria(categoria.id);
    expect(state.categorias()).not.toContainEqual(categoria);
  });

  it('TU-05 combina filtros e exige confirmação e estado elegível para baixa', () => {
    expect(state.filtrarComandas('', '')).toHaveLength(3);
    expect(state.filtrarComandas(' 103 ', 'Aguardando baixa')).toHaveLength(1);
    expect(state.filtrarComandas('10', '')).toHaveLength(0);
    expect(state.filtrarComandas('103', 'Aberta')).toHaveLength(0);
    expect(() => state.baixar(101, true)).toThrow();
    expect(() => state.baixar(103, false)).toThrow();
    state.baixar(103, true);
    expect(state.filtrarComandas('103', 'Paga')).toHaveLength(1);
  });

  it('TU-06 mantém o publicado separado do rascunho', () => {
    state.rascunho.update(config => ({ ...config, descricao: 'Descrição', categoriasVisiveis: [2] }));
    expect(state.publicado().descricao).toBe('');
    state.publicar();
    expect(state.publicado()).toMatchObject({ descricao: 'Descrição', categoriasVisiveis: [2] });
    expect(state.publicado().categoriasVisiveis).not.toBe(state.rascunho().categoriasVisiveis);
    state.rascunho.update(config => ({ ...config, descricao: 'Nova' }));
    expect(state.publicado().descricao).toBe('Descrição');
  });

  it('TU-10 normaliza telefone, rejeita dados inválidos e reaproveita cliente', () => {
    expect(() => state.abrirComanda({ ...cliente, nascimento: '2099-01-01' })).toThrow();
    expect(() => state.abrirComanda({ ...cliente, nascimento: '2024-02-30' })).toThrow();
    expect(() => state.abrirComanda({ ...cliente, telefone: '123' })).toThrow();
    expect(state.comandas()).toHaveLength(3);
    const criada = state.abrirComanda({ ...cliente, nome: 'Rita' });
    expect(criada).toMatchObject({ status: 'Aberta', telefoneCliente: '11999999999' });
    expect(criada.numeroMesa).toBeUndefined();
    expect(state.elegiveis()).toContainEqual(criada);
    expect(() => state.abrirComanda({ ...cliente, nascimento: '1991-01-01' })).toThrow();
    expect(state.abrirComanda(cliente).telefoneCliente).toBe(criada.telefoneCliente);
    expect(state.cliente(criada.telefoneCliente)?.nome).toBe('Rita');
  });

  it('TU-11 mantém histórico cancelado sem cobrança ou baixa', () => {
    state.cancelar(101);
    expect(state.filtrarComandas('101', 'Cancelada')[0]?.itens).toHaveLength(1);
    expect(state.mesas().find(mesa => mesa.numero === 2)?.emUso).toBe(true);
    expect(() => state.baixar(101, true)).toThrow();
    expect(state.fecharMesa(2)).toEqual([]);
    expect(state.filtrarComandas('101', 'Cancelada')).toHaveLength(1);
  });

  it('TU-12 bloqueia hierarquia inválida e exclusão com dependências', () => {
    const filha = state.salvarCategoria({ nome: 'Saladas', parentId: 1 });
    expect(() => state.salvarCategoria({ nome: 'Outra', parentId: filha.id })).toThrow();
    expect(() => state.salvarCategoria({ nome: 'Saladas', parentId: filha.id }, filha.id)).toThrow();
    expect(() => state.salvarCategoria({ nome: 'Entradas', parentId: 2 }, 1)).toThrow();
    expect(() => state.excluirCategoria(1)).toThrow();
    expect(() => state.excluirCategoria(2)).toThrow();
    expect(state.categorias()).toContainEqual(filha);
  });
});
