import { describe, expect, it } from 'vitest';
import { gerarRelatorios } from './demo-reports';

const referencia = new Date(2026, 11, 23, 12);

describe('TU-07 relatórios', () => {
  it('calcula pico, ranking e caixa para hoje e últimos sete dias', () => {
    const hoje = gerarRelatorios('hoje', '', '', referencia);
    expect(hoje).toMatchObject({ inicio: '2026-12-23', fim: '2026-12-23', dados: { entradas: 657000, pico: { hora: '20h', pessoas: 43 } } });
    expect(hoje.dados?.vendas[0]).toEqual({ nome: 'Chá gelado', unidades: 54 });
    const semana = gerarRelatorios('semana', '', '', referencia);
    expect(semana).toMatchObject({ inicio: '2026-12-17', fim: '2026-12-23', dados: { pessoas: 1319, entradas: 4211370 } });
    expect(gerarRelatorios('intervalo', semana.inicio, semana.fim, referencia)).toEqual(semana);
  });
  it('detalha apenas entradas por período e omite saídas e saldo em todos os filtros', () => {
    const hoje = gerarRelatorios('hoje', '', '', referencia);
    expect(hoje.dados?.lancamentos).toEqual([
      { periodo: 'Almoço', entradas: 224000 },
      { periodo: 'Tarde', entradas: 46800 },
      { periodo: 'Jantar', entradas: 386200 },
    ]);
    const semana = gerarRelatorios('semana', '', '', referencia);
    expect(semana.dados?.lancamentos).toEqual([
      { periodo: 'Almoço', entradas: 1435840 },
      { periodo: 'Tarde', entradas: 299988 },
      { periodo: 'Jantar', entradas: 2475542 },
    ]);
    const intervalo = gerarRelatorios('intervalo', '2026-12-22', '2026-12-23', referencia);
    expect(intervalo.dados?.lancamentos).toEqual([
      { periodo: 'Almoço', entradas: 407680 },
      { periodo: 'Tarde', entradas: 85176 },
      { periodo: 'Jantar', entradas: 702884 },
    ]);
    expect(intervalo.dados?.entradas).toBe(1195740);
    for (const { dados } of [hoje, semana, intervalo]) {
      expect(dados).not.toHaveProperty('saidas');
      expect(dados).not.toHaveProperty('saldo');
    }
  });
  it('distingue datas inválidas de intervalo válido sem dados', () => {
    for (const [de, ate] of [['', '2026-12-23'], ['2026-12-23', '2026-12-22'], ['2026-12-22', '2026-12-24']]) {
      expect(gerarRelatorios('intervalo', de, ate, referencia).erro).not.toBe('');
    }
    expect(gerarRelatorios('intervalo', '2025-01-01', '2025-01-02', referencia)).toMatchObject({ erro: '', dados: null });
  });
});
