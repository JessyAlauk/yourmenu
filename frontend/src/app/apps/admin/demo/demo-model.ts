export interface Mesa { numero: number; emUso: boolean }
export interface Cliente { telefone: string; nascimento: string; nome?: string; sobrenome?: string; email?: string }
export type Status = 'Aberta' | 'Aguardando baixa' | 'Paga' | 'Cancelada';
export interface Comanda { numero: number; numeroMesa?: number; telefoneCliente: string; status: Status; itens: { nome: string; precoCentavos: number }[]; entregaPendente: boolean }
export interface Categoria { id: number; nome: string; descricao?: string; parentId?: number; icone?: { tipo: 'simbolo' | 'imagem'; valor: string } }
export interface ItemCatalogo { id: number; categoriaId: number; nome: string; descricao?: string; precoCentavos: number; foto?: string }
export interface ConfiguracaoCardapio { descricao: string; corPrincipal: string; corFundo: string; logo?: string; capa?: string; categoriasVisiveis: number[] }
export const dinheiro = (value: number) => (value / 100).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
export const totalComanda = (comanda: Comanda) => comanda.itens.reduce((total, item) => total + item.precoCentavos, 0);
export const numeroMesa = (number: number) => String(number).padStart(2, '0');
export function dataLocal(date = new Date()): string {
  return [date.getFullYear(), numeroMesa(date.getMonth() + 1), numeroMesa(date.getDate())].join('-');
}
export function dataValida(text: string): boolean {
  const date = new Date(text + 'T00:00:00Z');
  return /^\d{4}-\d{2}-\d{2}$/.test(text) && !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === text;
}
