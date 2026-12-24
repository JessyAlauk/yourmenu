# Implementation

- Revisão 1
- Entradas [Plan revisão 2](01-plan.md) e [Arch revisão 1](02-arch.md), confirmados e liberados no [controle](00-execucao.md)
- Status **Concluído**

## Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `frontend/src/app/home.ts` | Conecta os componentes, o template e os estilos à Home existente | AT-01 a AT-06, CA-01 a CA-11 |
| `frontend/src/app/home.html` | Apresenta marca, exemplos de gestão, demonstração e licenciamento com e-mail fictício | AT-01 a AT-04, CA-01 a CA-04 e CA-06 |
| `frontend/src/app/home.css` | Aplica layout responsivo e paleta do protótipo com estilos encapsulados | AT-01 a AT-04, CA-01 a CA-04 e CA-06 |
| `frontend/src/app/menu-demo.ts` | Exibe catálogo local e mantém seleção, preços, quantidades e confirmação simulada | AT-03 e AT-05, CA-04, CA-05 e CA-07 a CA-09 |
| `frontend/src/app/license-contact.ts` | Valida formulário e abre mensagem pré-preenchida para seleção do destinatário no WhatsApp | AT-04 e AT-06, CA-06, CA-10 e CA-11 |
| `frontend/public/mesa-no-ponto.png` | Inclui o logo fornecido | AT-01, CA-01 |

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `npm run build` em `frontend/` | Sucesso | Bundle inicial de 322,56 kB em `frontend/dist/frontend/browser/` |
| `cmp frontend/dist/frontend/browser/mesa-no-ponto.png ../../output/mesa-no-ponto.png` | Sucesso | PNG do build idêntico ao arquivo fornecido |
| `git diff --check` | Sucesso | Nenhum problema de espaço em branco no diff rastreado |

## Bloqueios e informações para Tests

Bloqueios não se aplicam. `MenuDemo` e `LicenseContact` são os pontos de entrada dos cenários TU-01 a TU-07. A categoria usa rádio nativo, o botão de teste depende do resumo e a confirmação da simulação usa uma região de status. A abertura do WhatsApp usa `window.open`, que pode ser interceptado para inspecionar a URL e a mensagem sem iniciar comunicação externa. Os testes pertencem à etapa Tests.
