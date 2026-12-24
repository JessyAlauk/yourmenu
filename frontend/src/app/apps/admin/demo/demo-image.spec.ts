import { afterEach, describe, expect, it, vi } from 'vitest';
import { carregarImagem } from './demo-image';

afterEach(() => vi.unstubAllGlobals());
const imagem = (bytes = 1, tipo = 'image/png') => new File([new Uint8Array(bytes)], 'arquivo', { type: tipo });
function decodificador(largura: number, altura: number, falha = false) {
  vi.stubGlobal('Image', class {
    readonly naturalWidth = largura;
    readonly naturalHeight = altura;
    async decode() { if (falha) throw new Error('corrompida'); }
  });
}

describe('TU-04 validação de imagens', () => {
  it('aceita dimensões e bytes no limite e rejeita dimensão em qualquer eixo acima', async () => {
    decodificador(1024, 1024);
    await expect(carregarImagem(imagem(2 * 1024 * 1024), true)).resolves.toMatch(/^data:image\/png/);
    decodificador(1023, 1025);
    await expect(carregarImagem(imagem(), true)).rejects.toThrow(/1.024/);
  });
  it('rejeita tamanho, tipo e imagem corrompida', async () => {
    decodificador(10, 10, true);
    await expect(carregarImagem(imagem(2 * 1024 * 1024 + 1), true)).rejects.toThrow(/2 MB/);
    await expect(carregarImagem(imagem(1, 'image/svg+xml'), true)).rejects.toThrow();
    await expect(carregarImagem(imagem(), true)).rejects.toThrow(/imagem válido/);
  });
});
