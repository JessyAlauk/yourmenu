import { afterEach, describe, expect, it, vi } from 'vitest';
import { appearanceKey, readAppearance, saveAppearance } from './demo-appearance';

afterEach(() => { vi.unstubAllGlobals(); localStorage.clear(); });

describe('TU-08 aparência', () => {
  it('usa sistema por padrão e grava cada área separadamente', () => {
    expect(readAppearance('painel')).toBe('system');
    saveAppearance('painel', 'dark');
    expect(readAppearance('cardapio')).toBe('system');
    saveAppearance('cardapio', 'light');
    expect(readAppearance('painel')).toBe('dark');
    expect(readAppearance('cardapio')).toBe('light');
  });
  it('tolera valor inválido e armazenamento indisponível', () => {
    localStorage.setItem(appearanceKey('painel'), 'inexistente');
    expect(readAppearance('painel')).toBe('system');
    vi.stubGlobal('localStorage', {
      getItem: () => { throw new Error('indisponível'); },
      setItem: () => { throw new Error('indisponível'); },
    });
    expect(readAppearance('painel')).toBe('system');
    expect(() => saveAppearance('painel', 'dark')).not.toThrow();
  });
});
