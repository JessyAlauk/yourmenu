import { dataLocal, dataValida } from './demo-model';

export type Periodo = 'hoje' | 'semana' | 'intervalo';
const horas = [['12h', 18], ['13h', 34], ['14h', 21], ['15h', 9], ['18h', 12], ['19h', 26], ['20h', 43], ['21h', 30], ['22h', 13]] as const;
const produtos = [['Risoto de cogumelos', 38], ['Chá gelado', 54], ['Bruschetta', 31]] as const;
const caixa = [['Almoço', 224000], ['Tarde', 46800], ['Jantar', 386200]] as const;
const fatores = [1, .82, 1.17, .66, .94, .73, 1.09];

export function dataAnterior(referencia: Date, dias: number) {
  const date = new Date(referencia);
  date.setDate(date.getDate() - dias);
  return dataLocal(date);
}
export function gerarRelatorios(periodo: Periodo, de: string, ate: string, referencia = new Date()) {
  const hoje = dataLocal(referencia);
  const inicio = periodo === 'hoje' ? hoje : periodo === 'semana' ? dataAnterior(referencia, 6) : de;
  const fim = periodo === 'intervalo' ? ate : hoje;
  if (!dataValida(inicio) || !dataValida(fim) || inicio > fim || fim > hoje) {
    return { erro: 'Informe um intervalo válido com data final igual ou posterior à inicial e até hoje.', inicio, fim, dados: null };
  }
  const indices = Array.from({ length: 30 }, (_, index) => index).filter(index => {
    const data = dataAnterior(referencia, index);
    return data >= inicio && data <= fim;
  });
  if (!indices.length) return { erro: '', inicio, fim, dados: null };
  const soma = (value: number) => indices.reduce((total, index) => total + Math.round(value * fatores[index % fatores.length]), 0);
  const fluxo = horas.map(([hora, pessoas]) => ({ hora, pessoas: soma(pessoas) }));
  const pico = fluxo.reduce((maior, registro) => registro.pessoas > maior.pessoas ? registro : maior);
  const vendas = produtos.map(([nome, unidades]) => ({ nome, unidades: soma(unidades) })).sort((a, b) => b.unidades - a.unidades);
  const lancamentos = caixa.map(([periodo, entradas]) => ({ periodo, entradas: soma(entradas) }));
  const entradas = lancamentos.reduce((total, registro) => total + registro.entradas, 0);
  return { erro: '', inicio, fim, dados: { fluxo, pico, vendas, lancamentos, entradas,
    pessoas: fluxo.reduce((total, registro) => total + registro.pessoas, 0) } };
}
