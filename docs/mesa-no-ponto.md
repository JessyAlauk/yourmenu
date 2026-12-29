# Mesa no Ponto
_Requisitos e casos de uso da primeira versão_

## 1. Objetivo e escopo
O Mesa no Ponto permite que um estabelecimento publique um cardápio digital personalizado e receba pedidos de mesa e balcão. O cliente abre o cardápio pelo QR Code e envia pedidos pelo celular. No atendimento à mesa, o pedido é associado a uma comanda. A cozinha prepara os itens individualmente. O salão entrega os itens, confirma recebimentos e intermedeia cancelamentos.
A primeira versão inclui painel administrativo, cardápio público, painel do salão, portal da cozinha, caixa, estoque manual e relatórios.

### Atores
- **Cliente.** Consulta o cardápio, abre ou retoma uma comanda, envia pedidos, acompanha os itens e solicita a conta no pós-preparo.
- **Usuário principal.** Ativa a conta vinculada à licença, administra acessos e autoriza a exclusão de comandas.
- **Usuário secundário.** Acessa as áreas e realiza as operações definidas pelo perfil obrigatório.
- **Garçom.** Atende alertas, recebe pagamentos, entrega itens, verifica a maioridade presencialmente e intermedeia cancelamentos.
- **Cozinheiro.** Gerencia a fila, atualiza o preparo e decide sobre cancelamentos pelo portal da cozinha.

## 2. Regras gerais

### RG-01 — Dados temporários e purga
Telefone, nome e data de nascimento, quando coletados, pertencem ao atendimento em curso. O sistema padroniza o telefone e usa a data de nascimento para verificar maioridade. Os fluxos de mesa e balcão dispensam cadastro persistente no Customer Service.
- **Mesa.** O encerramento ou a exclusão da comanda dispara a purga. No pré-preparo, a baixa de um pedido mantém os dados temporários enquanto a comanda estiver aberta.
- **Balcão.** A baixa de cada pedido dispara a purga, tanto no pré-preparo quanto no pós-preparo, inclusive para pedidos lançados pelo atendente. O QR Code e o link público continuam ativos. A operação continua pelo número do pedido. Para pedido sem cobrança, o encerramento dispara a purga. O cancelamento definitivo de um pedido sem baixa também dispara a purga.
- **Execução.** A operação registra o disparo de forma durável e impede o uso dos dados pessoais no atendimento após o gatilho. A rotina orquestrada exclui esses dados e os vínculos de identificação nos serviços e nas cópias operacionais aplicáveis. A rotina pode repetir cada etapa com segurança, registra o resultado conforme RG-07 e sinaliza falhas pendentes.
- **Purga inicial.** Na entrada em produção, uma purga inicial remove os cadastros históricos existentes, suas cópias operacionais e referências. Para atendimentos ainda ativos na transição, migram apenas os dados temporários necessários à conclusão.

### RG-02 — Estabelecimento e mesa
O QR Code de mesa identifica a mesa e seu estabelecimento. O QR Code de balcão abre o link público do balcão do estabelecimento. Consultas e operações sobre mesas, comandas, pedidos, catálogo, caixa, estoque e equipe são restritas ao estabelecimento correspondente.

### RG-03 — Ocupação
Cada comanda ativa informa quantas pessoas representa. As vagas correspondem à capacidade da mesa menos a soma das pessoas vinculadas às comandas ativas. A mesa fica **Disponível** quando tem pelo menos uma vaga e **Cheia** quando tem zero. Uma abertura só é confirmada se houver vagas para todo o grupo, inclusive em tentativas simultâneas.

### RG-04 — Comandas e pedidos
A comanda pertence a uma mesa, tem identificador gerado pelo sistema e pode reunir vários pedidos. Cada pedido contém um ou mais itens. Cada item guarda a quantidade, o nome e o preço registrados no envio, além de seu status individual. Alterações ou exclusões no catálogo preservam o histórico de pedidos anteriores.

Pedidos de mesa pertencem a uma comanda. Pedidos de balcão são individuais e vinculados ao estabelecimento, sem mesa ou comanda. Uma sequência única por estabelecimento numera ambos os tipos de pedido e continua de um dia para o outro. O número é atribuído no registro, inclusive quando há pagamento pendente. Repetir o envio da mesma solicitação recupera o pedido e o número já registrados.

### RG-05 — Status de preparo
- **Enviado.** Item liberado para a fila da cozinha.
- **Em preparação.** A cozinha iniciou o preparo.
- **Feito.** A cozinha concluiu o preparo e o salão recebe um alerta de entrega para pedidos de mesa.
- **Cancelado.** Item retirado do atendimento com motivo registrado.
No pré-preparo, **Aguardando pagamento** é uma situação do pedido, anterior à entrada na fila. Pedidos de R$ 0,00 entram diretamente na fila, sem cobrança.

### RG-06 — Bebidas alcoólicas
O sistema verifica a maioridade pela data de nascimento do titular da comanda quando o pedido inclui uma bebida alcoólica. Menores podem acessar o cardápio e abrir comanda. Se o titular for menor ou se a maioridade não puder ser confirmada, o sistema bloqueia a bebida e permite revisar o pedido.
O garçom verifica presencialmente se a pessoa que vai comprar a bebida é menor, inclusive em comandas compartilhadas. Se identificar que a compra é para um menor, interrompe o atendimento da bebida e providencia o cancelamento. A seção 6 registra a exceção operacional quando o item já foi preparado ou pago.

### RG-07 — Histórico da venda e auditoria da purga
- **Histórico do pedido.** Preserva estabelecimento, número do pedido, data e hora, canal de atendimento, itens, quantidades, preços, descontos, total e registro de entrega. Os registros operacionais ficam sem vínculo de identificação do cliente.
- **Pagamentos e estornos.** Preserva valor, forma de pagamento, horário, operador responsável e referência da transação quando necessária à conciliação. Cada estorno fica vinculado ao pagamento original.
- **Trilha da purga.** Registra o identificador da tarefa, o motivo do disparo, as datas de início e conclusão e a referência interna do pedido ou da comanda, quando aplicável. Para cada serviço executado, registra as categorias de dados abrangidas, situação, horários, número de tentativas, quantidade de registros excluídos e código de falha, quando houver. Uma falha continua pendente até o processamento bem-sucedido. A tarefa só é concluída após todos os serviços aplicáveis concluírem suas etapas.
- **Auditoria da purga inicial.** Registra os totais processados por serviço e as falhas pendentes. A trilha usa metadados operacionais e códigos de resultado, sem valores apagados, identificadores de cadastro do cliente, mensagens de erro brutas ou cópias dos dados excluídos.
- **Documento fiscal.** Se uma obrigação aplicável exigir identificação do comprador, os campos exigidos ficam apenas no registro fiscal, com acesso restrito e retenção pelo prazo aplicável. Esses campos ficam fora do histórico operacional e da trilha da purga.

## 3. Painel administrativo e salão

### ADM-01 — Ativar conta e entrar
A ativação da conta principal é enviada ao e-mail cadastrado na compra da licença. O titular entra com a conta Google correspondente. O usuário secundário entra pelo Google com o e-mail previamente cadastrado pela administração. O sistema verifica o vínculo ativo com o estabelecimento e carrega as permissões do perfil. O Mesa no Ponto não armazena senhas.

### ADM-02 — Consultar a visão geral
A tela inicial mostra cada mesa com identificador, capacidade máxima, quantidade de comandas ativas, pessoas vinculadas, vagas e situação. Uma mesa com seis cadeiras e uma comanda para quatro pessoas aparece como disponível, com duas vagas. Conforme as permissões, a tela mostra prévias de caixa, horários de pico e itens mais pedidos na faixa horária atual.

### ADM-03 — Gerenciar mesas
O operador autorizado cadastra, consulta, altera e exclui mesas. O cadastro exige identificador único dentro do estabelecimento e capacidade inteira positiva. Alteração e exclusão exigem ausência de comandas ativas. A mesa tem um QR Code associado ao cardápio público.

### ADM-04 — Abrir e consultar comandas
O garçom ou operador autorizado informa mesa, telefone e quantidade de pessoas. Nome e sobrenome são opcionais. A data de nascimento, quando coletada para verificar maioridade, fica vinculada temporariamente à comanda. O sistema valida as vagas e gera o identificador da comanda. A consulta permite filtrar por status e identificador, ou por telefone enquanto a comanda estiver ativa e apresenta pedidos, itens, pagamentos e valor devido.

### ADM-05 — Alterar item e intermediar cancelamento
O operador autorizado pode alterar um item enquanto estiver **Enviado**. A alteração atualiza a fila, a comanda e o total e reaplica a regra de maioridade quando pertinente.
Para cancelar um item **Enviado** ou **Em preparação**, o garçom registra a solicitação e o motivo. A cozinha aprova ou recusa pelo portal. Depois da aprovação, o garçom confirma o cancelamento. O sistema registra quem solicitou, quem decidiu e quem executou. O item sai da fila ativa, aparece como **Cancelado** e o total é recalculado.
No fluxo regular, se o item passar para **Feito** antes da confirmação, o cancelamento é bloqueado, mesmo com aprovação anterior.

### ADM-06 — Receber pagamento, encerrar e estornar
O estabelecimento escolhe o modo de pagamento. O garçom ou administrador autorizado confirma manualmente o recebimento nesta versão.
- **Pré-preparo.** O pedido com valor a pagar fica **Aguardando pagamento**. O painel do salão recebe um alerta com mesa, pedido e total para o garçom levar a maquininha ou receber em espécie. A baixa integral por pedido registra a entrada e libera os itens para a cozinha. Pedidos de R$ 0,00 seguem diretamente para preparo, sem alerta de cobrança nem entrada no caixa. A comanda continua aberta para novos pedidos e o garçom a encerra após a conclusão dos pedidos, liberando as vagas.
- **Pós-preparo.** O cliente solicita a conta e o salão recebe um alerta. A baixa integral da comanda é permitida quando todos os itens cobrados estão **Feitos**. Itens cancelados ficam fora da cobrança. Um total de R$ 0,00 pode ser encerrado após a conclusão dos itens, sem registro de recebimento. A baixa encerra a comanda e libera as vagas.
- **Caixa.** Cada item pago gera uma entrada uma única vez. Repetir a confirmação do recebimento não duplica lançamentos nem libera novamente os itens.
- **Estorno integral.** Um usuário autorizado seleciona o pagamento, informa o motivo e registra a devolução. O sistema preserva o recebimento original e registra uma devolução vinculada. Cada pagamento pode ser estornado uma vez. O estorno mantém a situação da comanda.

A tela de cobrança oferece a **Calculadora de divisão** no pré-preparo e no pós-preparo. O operador informa um número inteiro positivo de pessoas. O sistema divide o valor a pagar em centavos e distribui os centavos restantes, um por parte, até que a soma corresponda ao total. Para R$ 100,00 entre 3 pessoas, exibe R$ 33,34, R$ 33,33 e R$ 33,33. A divisão é apenas para consulta e a baixa continua única pelo valor total.

### ADM-07 — Excluir comanda
A exclusão é reservada ao usuário principal e só é permitida para comanda vazia ou com todos os itens cancelados. A operação preserva o histórico e libera as vagas se a comanda estiver ativa. A devolução de pagamentos registrados é tratada pelo fluxo de estorno.

### ADM-08 — Gerenciar categorias e subcategorias
O operador autorizado cadastra categorias e subcategorias com nome, descrição e ícone. Pode escolher um ícone do sistema ou enviar uma imagem JPG ou PNG. A subcategoria deve pertencer a uma categoria. Ambas podem ser editadas a qualquer momento.
A exclusão de subcategoria exige ausência de itens vinculados. A exclusão de categoria verifica os vínculos da categoria e das respectivas subcategorias. Se estiverem livres, a categoria e todas as suas subcategorias são excluídas na mesma operação.
Categoria e subcategoria têm disponibilidade própria. Ocultar uma categoria oculta suas subcategorias e itens. Ocultar uma subcategoria oculta seus itens. Ao reexibir qualquer uma delas, o sistema preserva as configurações de disponibilidade dos registros vinculados.

### ADM-09 — Gerenciar itens do cardápio
O sistema exige **nome, categoria e preço**. Preço ausente ou negativo impede o salvamento. Itens gratuitos devem ter preço de **R$ 0,00**. Descrição, subcategoria e foto são opcionais. A subcategoria selecionada deve pertencer à categoria escolhida.
O operador autorizado pode marcar o item como **Bebida alcoólica**, mudar sua disponibilidade, editar ou excluir a qualquer momento. Itens indisponíveis ou excluídos saem do cardápio público e ficam bloqueados para novos pedidos.

### ADM-10 — Gerenciar usuários e perfis
O administrador autorizado cadastra os usuários secundários com nome e e-mail. Todo usuário deve estar vinculado a um perfil. O administrador cria o perfil antes do vínculo quando ainda não houver um adequado. O cadastro de garçons e cozinheiros é feito nesta seção.
O perfil define acesso às áreas, incluindo salão e cozinha, com níveis de sem acesso, visualização ou edição, conforme a seção. Alterações no perfil afetam todos os usuários vinculados. Só é possível excluir um perfil sem usuários vinculados. Remover um usuário revoga o acesso e mantém sua identificação no histórico.
Como regra proposta de delegação, um administrador secundário só concede permissões que já possui. A exclusão de comandas continua reservada ao usuário principal.

### ADM-11 — Consultar caixa e lançar despesas
O painel mostra entradas de itens pagos, despesas manuais, devoluções de estornos, saldo e indicadores resumidos de operação. O usuário com permissão registra uma despesa com valor, descrição e foto opcional da nota fiscal. O sistema identifica o autor. A exclusão do lançamento é reservada ao autor ou ao usuário principal, conforme o acesso à seção.

### ADM-12 — Controlar estoque
O operador autorizado cadastra categorias e produtos com nome, categoria e quantidade. A equipe registra entradas e saídas manualmente e consulta o saldo. A categoria pode ser alterada e sua exclusão exige ausência de produtos vinculados. O ajuste do saldo e a disponibilidade dos itens no cardápio são operados separadamente pela equipe.

### ADM-13 — Consultar relatórios
O usuário autorizado seleciona um período e consulta faturamento, totais e médias de entradas e saídas, horários de pico e itens mais pedidos por hora e dia da semana. Os relatórios financeiros reconhecem a receita na confirmação do pagamento e apresentam os estornos vinculados aos recebimentos.
A proposta inicial usa médias diárias, mede a demanda pelo horário de confirmação do pedido, exclui itens cancelados dessa métrica e agrupa resultados no fuso horário do estabelecimento.

### ADM-14 — Personalizar e publicar o cardápio
O operador pode selecionar um modelo, como bar, choperia, sushi bar ou cafeteria, e ajustar fontes, cores e bordas de itens, categorias e subcategorias. Pode incluir até cinco fotos de capa, logo, nome e descrição do estabelecimento. O cardápio reutiliza as imagens do catálogo e reflete sua disponibilidade.
O rodapé pode exibir nome, endereço, mapa, redes sociais, telefone, link de avaliação no Google e formulário de sugestões e reclamações. O formulário exige um e-mail de recebimento para ser habilitado.

### ADM-15 — Atender alertas do salão
A caixa de alertas é compartilhada pela equipe autorizada. Recebe avisos de **pedido aguardando pagamento**, **conta solicitada** e **item pronto**. Cada alerta identifica a mesa ou o pedido de balcão e traz os dados do atendimento. Um garçom pode assumir o alerta e ficar identificado para a equipe.

### ADM-16 — Ativar e divulgar o balcão
O operador autorizado pode ativar o balcão com zero mesas cadastradas. O sistema disponibiliza um link público para compartilhar e um QR Code próprio para imprimir. O balcão pode operar junto com as mesas.

### ADM-17 — Lançar pedido de balcão pelo atendente
A equipe oferece primeiro o link ou o QR Code para o próprio cliente fazer o pedido. Se ele não conseguir concluir por esse caminho, o atendente autorizado seleciona **Balcão**, informa um telefone válido e os itens, e confirma. O nome é opcional. O telefone e o nome ficam no contexto temporário do pedido. O painel exibe o número para o atendente informar ao cliente.

### ADM-18 — Receber pagamento e confirmar retirada no balcão
O estabelecimento configura a modalidade de pagamento do balcão no administrativo. A cobrança é individual por pedido, tanto pelo link quanto pelo painel, com confirmação manual pela equipe autorizada.
- **Pré-preparo.** O pedido com valor a pagar fica **Aguardando pagamento**. A confirmação da baixa libera os itens para a cozinha.
- **Pós-preparo.** Os itens entram na fila assim que liberados. A equipe pode chamar pelo número quando o pedido estiver pronto e confirma a entrega após registrar o pagamento.
- **Retirada.** A equipe confere o número e confirma uma única entrega do pedido inteiro. Pedidos de R$ 0,00 seguem sem registro de recebimento.

A tela de cobrança oferece a mesma **Calculadora de divisão** de ADM-06 nos dois modos. A baixa integral do pedido dispara a purga de RG-01 e o acompanhamento permanece disponível.

## 4. Cardápio e comanda do cliente

### CLI-01 — Consultar pelo QR Code
O cliente lê o QR Code da mesa e navega pelo cardápio, com categorias, subcategorias, descrições, preços e rodapé. A consulta está disponível mesmo se a mesa estiver cheia. QR Code inválido ou de mesa desativada impede a abertura de comanda.

### CLI-02 — Abrir comanda
O cliente escolhe abrir uma comanda ou tenta pedir um item. Informa telefone, data de nascimento e quantidade de pessoas. Nome e sobrenome são opcionais. O sistema padroniza o telefone e abre a comanda quando houver vagas para o grupo, vinculando os dados temporários à comanda. Se já existir comanda ativa para o telefone na mesa, direciona para a comanda existente. Quando a abertura começa pela escolha de um item, o cliente pode voltar à seleção.

### CLI-03 — Sair e retomar comanda
Sair da sessão mantém a comanda aberta. Para retomar, o cliente volta pelo QR Code da mesma mesa e informa **apenas o telefone**. O sistema busca a comanda ativa no contexto da mesa e do estabelecimento e exibe pedidos, status e total. Se não encontrar, informa que o telefone não tem comanda ativa naquela mesa. A retomada preserva a ocupação.

### CLI-04 — Enviar pedidos
Com uma comanda ativa, o cliente envia quantos pedidos precisar, com um ou mais itens em cada pedido. Na confirmação, o sistema valida disponibilidade, preço e maioridade quando houver bebida alcoólica. Se algum dado mudar ou impedir o envio, o cliente pode revisar a seleção. Uma nova tentativa do mesmo envio após falha de conexão deve gerar um único pedido.
No pré-preparo, pedidos cobrados aguardam a baixa para entrar na fila e pedidos de R$ 0,00 seguem imediatamente. No pós-preparo, os itens entram na fila na confirmação do pedido.

### CLI-05 — Acompanhar, pedir cancelamento e solicitar a conta
A comanda mostra pedidos, status individuais e valor devido. A interface informa que os status são atualizados dentro da comanda. Os avisos de atendimento são destinados à equipe do salão. Para pedir cancelamento, o cliente chama o garçom. No pós-preparo, a opção **Solicitar conta** gera um alerta no salão.

### CLI-06 — Enviar reclamação ou sugestão
Quando o formulário está habilitado, o cliente pode enviar uma mensagem no rodapé. O sistema encaminha a mensagem ao e-mail configurado e informa o resultado do envio.

### CLI-07 — Fazer e acompanhar pedido pelo link do balcão
O cliente abre o link compartilhado ou escaneia o QR Code. Com o balcão ativo, o cardápio indica **Retire seu pedido no balcão** e permite confirmar o pedido sem selecionar mesa ou abrir comanda. Ao concluir, o cliente vê o número, o resumo e o acesso ao acompanhamento. Se houver cobrança pendente, vê **Aguardando pagamento**.
Quando todos os itens ativos estiverem feitos, o acompanhamento indica que o pedido está pronto e orienta a retirada pelo número. Itens cancelados ficam fora da verificação. Um pedido integralmente cancelado fica indisponível para retirada. Após a confirmação da equipe, o acompanhamento mostra **Pedido entregue**.

## 5. Portal da cozinha

### COZ-01 — Consultar a fila
O cozinheiro autorizado entra com sua conta Google. O portal exibe cada item separadamente com nome, quantidade, número do pedido, destino (mesa ou balcão) e status. A fila é compartilhada pelos dois tipos de atendimento. A ordenação inicial proposta é pela entrada na fila, a partir do item mais antigo. Os itens de um mesmo pedido podem ter status diferentes.

### COZ-02 — Iniciar preparo ou decidir sobre cancelamento
O cozinheiro altera um item **Enviado** para **Em preparação**. Por falta de insumos, pode cancelar diretamente um item **Enviado**, com motivo obrigatório. Quando o garçom solicita o cancelamento de um item **Enviado** ou **Em preparação**, a cozinha aprova ou recusa pelo portal. O garçom confirma a execução do cancelamento aprovado.
O sistema revalida o status antes de aplicar cada ação. Se outro operador tiver atualizado o item, o portal apresenta o estado vigente e bloqueia ações incompatíveis.

### COZ-03 — Concluir preparo e avisar o salão
O cozinheiro altera um item **Em preparação** para **Feito**. Em pedidos de mesa, a comanda é atualizada e o painel do salão recebe um alerta com item, pedido e mesa. Uma nova confirmação da mesma conclusão gera um único alerta. O garçom pode entregar os itens à mesa conforme ficam prontos. No balcão, a retirada segue ADM-18 e CLI-07.

## 6. Pontos de implementação a validar
- **Bebida alcoólica já feita ou paga.** A equipe deve interromper a entrega e providenciar o cancelamento se identificar uma compra para menor. Falta definir a operação para um item já **Feito**, pois o cancelamento regular é bloqueado nesse estado.
- **Cancelamento após pagamento.** No pré-preparo, um item pago pode ser cancelado por falta de insumos ou mediante aprovação. É preciso definir a devolução referente a parte de um pedido, inclusive bebida alcoólica em pedido misto. A operação aprovada até aqui é o estorno integral por pagamento.
- **Edição de itens.** Falta definir os campos editáveis e como tratar alteração de valor após o recebimento no pré-preparo.
- **Estoque e indicadores.** Falta definir unidades de medida, tratamento de saldo negativo e janelas dos indicadores operacionais, além de confirmar as métricas propostas.
- **Transição e purga.** Mapear cadastros históricos, referências e cópias operacionais. Definir a expiração de backups e a reaplicação da purga antes de disponibilizar dados restaurados.

## 7. Evoluções previstas
- **Lista de espera.** Cadastro, ordenação e chamada de grupos quando houver mesa compatível.
- **Integração com maquininhas.** Validação automática do pagamento presencial.
- **Delivery com pagamento online.** O cliente poderá pedir pelo cardápio digital, informar o endereço de entrega e pagar online. O estabelecimento acompanhará a confirmação do pagamento e o andamento do pedido no painel.
- **IA personalizada.** Recomendações de pratos, previsão de demanda e de preparo, análise de padrões de consumo e desperdício e apoio ao controle de estoque.
