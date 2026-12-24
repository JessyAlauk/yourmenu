import { afterEach, describe, expect, it, vi } from 'vitest';
import { DemoNotices } from './demo-notices';

afterEach(() => vi.useRealTimers());

describe('TU-09 avisos do painel', () => {
  it('exibe por cinco segundos e encerra manualmente', () => {
    vi.useFakeTimers();
    const notices = new DemoNotices();
    notices.mostrar('Cadastro concluído');
    vi.advanceTimersByTime(4999);
    expect(notices.atual()?.mensagem).toBe('Cadastro concluído');
    vi.advanceTimersByTime(1);
    expect(notices.atual()).toBeNull();
    notices.falha(new Error('Dados inválidos'));
    expect(notices.atual()).toEqual({ mensagem: 'Dados inválidos', erro: true });
    notices.fechar();
    expect(notices.atual()).toBeNull();
  });
  it('reinicia a duração ao trocar de aviso', () => {
    vi.useFakeTimers();
    const notices = new DemoNotices();
    notices.mostrar('Primeiro');
    vi.advanceTimersByTime(4000);
    notices.mostrar('Segundo');
    vi.advanceTimersByTime(1000);
    expect(notices.atual()?.mensagem).toBe('Segundo');
    vi.advanceTimersByTime(4000);
    expect(notices.atual()).toBeNull();
  });
});
