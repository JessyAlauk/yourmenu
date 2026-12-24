export async function carregarImagem(file: File, icone = false): Promise<string> {
  const maxMb = icone ? 2 : 5;
  if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type) || !file.size || file.size > maxMb * 1024 * 1024) {
    throw new Error(`Escolha uma imagem PNG, JPEG ou WebP de até ${maxMb} MB.`);
  }
  const url = await new Promise<string>((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(new Error('Não foi possível ler a imagem.'));
    reader.readAsDataURL(file);
  });
  const image = new Image();
  image.src = url;
  try { await image.decode(); } catch { throw new Error('Escolha um arquivo de imagem válido.'); }
  if (icone && Math.max(image.naturalWidth, image.naturalHeight) > 1024) throw new Error('A imagem deve ter no máximo 1.024 × 1.024 px.');
  return url;
}
