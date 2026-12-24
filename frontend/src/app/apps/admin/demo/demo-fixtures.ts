import { Categoria, Cliente, Comanda, ConfiguracaoCardapio, ItemCatalogo, Mesa } from './demo-model';

export const mesasIniciais: Mesa[] = Array.from({ length: 6 }, (_, index) => ({
  numero: index + 1, emUso: [2, 5].includes(index + 1)
}));
export const clientesIniciais: Cliente[] = ['Ana', 'Bruno', 'Carla'].map((nome, index) => ({
  nome, telefone: '1100000000' + (index + 1), nascimento: '1995-01-01'
}));
export const comandasIniciais: Comanda[] = [
  { numero: 101, numeroMesa: 2, telefoneCliente: '11000000001', status: 'Aberta', itens: [{ nome: 'Risoto de cogumelos', precoCentavos: 5400 }], entregaPendente: false },
  { numero: 102, numeroMesa: 5, telefoneCliente: '11000000002', status: 'Aberta', itens: [{ nome: 'Bruschetta', precoCentavos: 2400 }], entregaPendente: true },
  { numero: 103, numeroMesa: 3, telefoneCliente: '11000000003', status: 'Aguardando baixa', itens: [{ nome: 'Chá gelado', precoCentavos: 1200 }], entregaPendente: false }
];
export const categoriasIniciais: Categoria[] = [
  { id: 1, nome: 'Entradas', icone: { tipo: 'simbolo', valor: '🥗' } },
  { id: 2, nome: 'Pratos', icone: { tipo: 'simbolo', valor: '🍽️' } },
  { id: 3, nome: 'Bebidas', icone: { tipo: 'simbolo', valor: '🥤' } }
];
export const itensIniciais: ItemCatalogo[] = [
  { id: 1, categoriaId: 1, nome: 'Bruschetta', descricao: 'Pão tostado com tomate e manjericão.', precoCentavos: 2400 },
  { id: 2, categoriaId: 2, nome: 'Risoto de cogumelos', descricao: 'Arroz arbóreo, cogumelos e parmesão.', precoCentavos: 5400 },
  { id: 3, categoriaId: 3, nome: 'Chá gelado', descricao: 'Chá preto com limão.', precoCentavos: 1200 }
];
export const configuracaoInicial: ConfiguracaoCardapio = { descricao: '', corPrincipal: '#4b6175', corFundo: '#f4f2ed', categoriasVisiveis: [1, 2, 3] };
