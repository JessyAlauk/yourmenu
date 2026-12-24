export function contrastingText(fundo: string) {
  const canais = fundo.slice(1).match(/.{2}/g)?.map(canal => parseInt(canal, 16) / 255) ?? [];
  if (canais.length !== 3) return '#fff';
  const linear = canais.map(canal => canal <= .04045 ? canal / 12.92 : ((canal + .055) / 1.055) ** 2.4);
  return .2126 * linear[0] + .7152 * linear[1] + .0722 * linear[2] > .179 ? '#000' : '#fff';
}
