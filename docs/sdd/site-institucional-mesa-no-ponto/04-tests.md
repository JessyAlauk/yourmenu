# Tests

- Revisão 1
- Entradas [Plan revisão 2](01-plan.md), [Arch revisão 1](02-arch.md) e [Implementation revisão 1](03-implementation.md), liberados no [controle](00-execucao.md)
- Status **Concluído**

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-04 | `menu-demo.spec.ts` — Identificação do exemplo, categoria inicial e preço em BRL | Passou |
| TU-02 | CA-05 | `menu-demo.spec.ts` — Alternância para Bebidas com preservação do pedido | Passou |
| TU-03 | CA-07 | `menu-demo.spec.ts` — Aviso de pedido vazio e envio desabilitado | Passou |
| TU-04 | CA-08 | `menu-demo.spec.ts` — Quantidades por item e total de R$ 76,00 entre categorias | Passou |
| TU-05 | CA-09 | `menu-demo.spec.ts` — Confirmação da simulação, reinício e nova seleção | Passou |
| TU-06 | CA-10 | `license-contact.spec.ts` — Quatro casos de campos inválidos, com erro associado, nome acessível do botão e nenhuma abertura externa | Passou |
| TU-07 | CA-11 | `license-contact.spec.ts` — URL HTTPS sem número e mensagem decodificada com os dados preenchidos | Passou |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| Não se aplica | Os testes usam Angular TestBed, Vitest e jsdom já configurados. A abertura externa é substituída por um dublê local de `window.open` nos testes do formulário. | Cenários TU-01 a TU-07 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `npm test -- --watch=false` em `frontend/` | Sucesso | Vitest 4.1.12 executou 17 testes em 6 arquivos, todos aprovados. Os dois novos arquivos executaram 10 casos para os sete cenários. |

## Bloqueios

Não se aplica. Nenhum impedimento na execução da suíte unitária.
