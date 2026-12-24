# Implementation

- Revisão 2
- Entradas [Plan 5 confirmado](01-plan.md), [Arch 3 confirmado](02-arch.md), Implementation 1, [Review 1](05-review.md) e protótipo interativo aprovado.
- Status **Concluído**

## Correções da revisão 2

Os quatro arquivos abaixo estão em `frontend/src/app/apps/admin/demo/`. O inventário da revisão 1 é preservado na seção seguinte.

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `demo-reports.ts` | Amostras, agregação e contrato de caixa mantêm apenas as entradas em centavos, com total e detalhamento por período. | AT-07, CA-11 |
| `demo-overview.html` | Apresenta total e entradas por período. | AT-07, CA-11 |
| `demo-shell.css` | Define largura do seletor em CSS, limitada à viewport, separa dimensões dos cartões e evita corte na prévia enquanto o seletor está aberto. | AT-01 e AT-08, CA-01 e CA-12 |
| `demo-appearance.ts` | Remove a regra de largura do template. Escolha, foco e opções seguem o fluxo existente. | AT-08, CA-01 e CA-12 |

## Código entregue na revisão 1

Os caminhos a partir de `frontend/src/app/` são apresentados abaixo. Os componentes e serviços de demonstração ficam em `apps/admin/demo/`.

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `app.routes.ts`, `apps/admin/admin.routes.ts`, `apps/menu/menu.routes.ts`, `apps/tab/tab.routes.ts` | Composição das rotas por área, com demonstração lazy antes de `:slug` e preservação de guards, URLs e dados de rota operacionais. | AT-01, CA-01 |
| `apps/admin/admin.ts`, `apps/shared/customer.ts`, `apps/menu/public-menu.ts`, `home.ts`, `home.html` | Move os componentes operacionais e compartilhados, ajusta seus imports e oferece navegação institucional para a demonstração. | AT-01, CA-01 |
| `demo.routes.ts`, `demo-shell.ts`, `demo-shell.html`, `demo-shell.css` | Shell responsivo, menu retrátil, rotas filhas, escopo de providers e estilos limitados ao painel. | AT-01 e AT-08, CA-01, CA-12 e CA-13 |
| `demo-state.ts`, `demo-model.ts`, `demo-fixtures.ts` | Modelos tipados, estado com signals, dados sintéticos, operações de mesas, comandas, catálogo e publicação local. | AT-02 a AT-05, CA-02 a CA-09 e CA-14 a CA-16 |
| `demo-overview.ts`, `demo-overview.html`, `demo-reports.ts` | Filtros temporais, fluxo de pessoas, ranking de produtos, caixa e panorama de mesas. | AT-07, CA-11 |
| `demo-tables.ts`, `demo-tables.html` | Numeração incremental, exclusão, vínculo condicional, atendimento, entrega simulada e fechamento. | AT-02 e AT-04, CA-02, CA-03, CA-04 e CA-07 |
| `demo-commands.ts`, `demo-commands.html`, `demo-command-form.ts`, `demo-command-detail.ts` | Consulta reativa, abertura manual, detalhe compartilhado, cancelamento e baixa simulada. | AT-04, CA-04, CA-07, CA-08, CA-14 e CA-15 |
| `demo-catalog.ts`, `demo-catalog.html`, `demo-image.ts` | Categorias, subcategorias e itens com formulários separados, consulta e validação de imagem antes da aplicação. | AT-03 e AT-05, CA-05, CA-06, CA-09 e CA-16 |
| `demo-customization.ts`, `demo-customization.html`, `demo-menu-preview.ts` | Edição do rascunho, publicação simulada, navegação horizontal, itens verticais e aparência independente do cardápio. | AT-05, CA-09 e CA-12 |
| `demo-dialog.ts`, `demo-appearance.ts`, `demo-notices.ts` | Diálogo nativo, seletor de tema persistente, aviso de cinco segundos com barra e ×. | AT-08, CA-01, CA-12 e CA-13 |

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `npm run build` em `frontend/` | Sucesso, sem avisos na execução final. | Bundle em `frontend/dist/frontend/`, com chunks lazy para o shell e as cinco seções. |
| `git diff --check` | Sucesso. | Sem erros de espaços ou marcadores no diff rastreado. |

## Bloqueios e informações para Tests

Nenhum bloqueio identificado para Tests. O relatório de caixa expõe `dados.entradas` e `dados.lancamentos`, com cada lançamento no formato `{ periodo, entradas }`. O seletor compartilhado continua disponível tanto no painel quanto na prévia do cardápio. A confirmação visual nas larguras de toque e desktop e os testes unitários são verificações das etapas Review e Tests, respectivamente.
