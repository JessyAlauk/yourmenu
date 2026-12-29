# YourMenu — DER inicial do Mesa no Ponto

**Status:** modelo lógico revisado conforme os requisitos aprovados e o plano de implementação atualizado. As entidades e restrições orientam o desenho da primeira versão. Esquema físico, nomes finais e fronteiras de implantação serão definidos na arquitetura.

[Plano de implementação](plano-implementacao-yourmenu.md)

## 1. Identidade, equipe e mesas

```mermaid
erDiagram
    ESTABLISHMENT {
        uuid id PK
        string slug UK
        string name
        string time_zone
        string payment_mode
        boolean counter_enabled
        string counter_payment_mode
        bigint last_order_number
    }
    GOOGLE_ACCOUNT {
        uuid id PK
        string google_subject UK
        string email
    }
    TEAM_MEMBER {
        uuid id PK
        uuid establishment_id FK
        uuid google_account_id FK "Optional until activation"
        uuid role_id FK "Required for secondary users"
        string registered_email
        string type
        string status
    }
    ROLE {
        uuid id PK
        uuid establishment_id FK
        string name
    }
    ROLE_PERMISSION {
        uuid role_id PK, FK
        string section PK
        string level
    }
    DINING_TABLE {
        uuid id PK
        uuid establishment_id FK
        string identifier
        string qr_code UK
        int capacity
    }
    TAB {
        uuid id PK
        uuid table_id FK
        int party_size
        string status
        datetime opened_at
        datetime closed_at "Optional"
    }
    ESTABLISHMENT ||--o{ TEAM_MEMBER : has
    GOOGLE_ACCOUNT o|--o{ TEAM_MEMBER : authenticates
    ESTABLISHMENT ||--o{ ROLE : defines
    ROLE o|--o{ TEAM_MEMBER : authorizes
    ROLE ||--o{ ROLE_PERMISSION : defines
    ESTABLISHMENT ||--o{ DINING_TABLE : has
    DINING_TABLE ||--o{ TAB : receives
```

- **Equipe.** A proposta usa um membro principal ativo por estabelecimento, perfil obrigatório para secundários e permissões por seção. O membro pode existir antes de vincular sua conta Google. A identidade Google e o vínculo com o estabelecimento são conceitos distintos.
- **Mesa e comanda.** Identificador de mesa único por estabelecimento. Comanda ativa única por combinação de mesa e telefone temporário normalizado. O número de pessoas é inteiro positivo. A disponibilidade é derivada da soma das comandas ativas, com verificação transacional na abertura.

## 2. Cardápio e publicação

```mermaid
erDiagram
    ESTABLISHMENT ||--o| MENU : publishes
    THEME_TEMPLATE o|--o{ MENU : provides_template_for
    MENU ||--o{ COVER_PHOTO : displays
    MENU ||--o{ MENU_CATEGORY : organizes
    MENU_CATEGORY ||--o{ SUBCATEGORY : groups
    MENU_CATEGORY ||--o{ MENU_ITEM : contains
    SUBCATEGORY o|--o{ MENU_ITEM : classifies
    MENU {
        uuid id PK
        uuid establishment_id FK, UK
        uuid theme_template_id FK "Optional"
        string display_name
        string description
        string logo_reference
        json visual_settings
        json footer_settings
        string feedback_email "Optional"
    }
    THEME_TEMPLATE {
        uuid id PK
        string name
        json default_settings
    }
    COVER_PHOTO {
        uuid id PK
        uuid menu_id FK
        string image_reference
        int sort_order
    }
    MENU_CATEGORY {
        uuid id PK
        uuid menu_id FK
        string name
        string description
        string icon_reference
        boolean available
    }
    SUBCATEGORY {
        uuid id PK
        uuid category_id FK
        string name
        string description
        string icon_reference
        boolean available
    }
    MENU_ITEM {
        uuid id PK
        uuid category_id FK
        uuid subcategory_id FK "Optional"
        string name
        string description "Optional"
        decimal price
        string photo_reference "Optional"
        boolean alcoholic
        boolean available
    }
```

- Preço obrigatório e maior ou igual a zero. A subcategoria escolhida deve pertencer à categoria do item.
- Disponibilidade efetiva depende do item e de seus ancestrais. A publicação permite até cinco capas. Referências de mídia representam uploads ou ícones do sistema.
- Configuração visual e rodapé são agrupamentos lógicos. A modelagem física pode detalhá-los conforme as consultas e as validações necessárias.

## 3. Pedidos, preparo e atendimento

```mermaid
erDiagram
    ESTABLISHMENT ||--o{ ORDER : receives
    TAB o|--o{ ORDER : includes
    TEAM_MEMBER o|--o{ ORDER : enters
    TEAM_MEMBER o|--o{ ORDER : confirms_delivery
    ORDER ||--|{ ORDER_ITEM : contains
    MENU_ITEM o|--o{ ORDER_ITEM : references
    ORDER_ITEM ||--o{ CANCELLATION_REQUEST : receives
    ESTABLISHMENT ||--o{ SERVICE_ALERT : provides
    TAB o|--o{ SERVICE_ALERT : contextualizes
    ORDER o|--o{ SERVICE_ALERT : triggers
    ORDER_ITEM o|--o{ SERVICE_ALERT : triggers
    TEAM_MEMBER o|--o{ SERVICE_ALERT : claims
    ORDER {
        uuid id PK
        uuid establishment_id FK
        uuid tab_id FK "Required for table orders"
        bigint order_number
        string service_type "Table or counter"
        string counter_source "Public link or staff"
        uuid entered_by FK "Required for staff orders"
        string payment_mode "Applied at creation"
        datetime delivered_at "Counter delivery"
        uuid delivered_by FK "Counter delivery"
        string submission_key
        string state
        datetime confirmed_at
        decimal discount_total
        decimal total
    }
    ORDER_ITEM {
        uuid id PK
        uuid order_id FK
        uuid menu_item_id FK "Optional reference"
        string recorded_name
        decimal recorded_unit_price
        boolean recorded_alcoholic
        int quantity
        string preparation_status "Set upon release"
        datetime released_at "Optional"
        string cancellation_reason "Optional"
    }
    CANCELLATION_REQUEST {
        uuid id PK
        uuid order_item_id FK
        uuid requested_by FK
        uuid decided_by FK "Optional"
        uuid confirmed_by FK "Optional"
        string reason
        string status
    }
    SERVICE_ALERT {
        uuid id PK
        uuid establishment_id FK
        uuid tab_id FK "Table context only"
        uuid order_id FK "Required for counter alerts"
        uuid order_item_id FK "Optional"
        uuid assignee_id FK "Optional"
        string type
        string status
        string event_key UK
    }
```

- O QR Code de balcão aponta para o link público do estabelecimento, identificado pelo slug. O registro do pedido exige que o balcão esteja ativo. O link público permanece associado ao estabelecimento e é reutilizado entre pedidos, inclusive após a baixa e a purga.
- Todo pedido pertence a um estabelecimento. A comanda é obrigatória para mesa e ausente no balcão. No balcão, pedidos lançados pela equipe exigem autor e telefone normalizado nos dados temporários. O nome é opcional. Toda referência operacional respeita o estabelecimento do pedido.
- A combinação de `establishment_id` e `order_number` é única. Mesa e balcão usam o mesmo contador `last_order_number`, contínuo entre dias. A prevenção de reenvios, o avanço do contador e o registro do pedido ocorrem na mesma transação. A chave de envio é única por comanda em pedidos de mesa e por estabelecimento em pedidos de balcão. Reenvios retornam o pedido original.
- A retirada exige pelo menos um item ativo e todos os itens ativos feitos. A confirmação valida o pagamento quando aplicável e registra data e responsável uma única vez.
- A referência de catálogo pode ser removida quando o item é excluído. Os dados registrados preservam o histórico.
- A fila única por estabelecimento é derivada dos itens liberados e identifica o destino pelo tipo de atendimento e pelo número do pedido. O pedido pode aguardar pagamento sem que seus itens tenham status de preparo. Cada solicitação admite decisão e confirmação distintas.
- O alerta de item pronto referencia o item. O de cobrança no pré-preparo referencia o pedido. O de conta solicitada referencia a comanda. Os responsáveis pelo cancelamento e pelo alerta pertencem ao mesmo estabelecimento.

## 4. Financeiro e estoque

```mermaid
erDiagram
    ESTABLISHMENT ||--o{ CASH_ENTRY : records
    TAB o|--o{ PAYMENT : contextualizes
    ORDER o|--o| PAYMENT : settles
    PAYMENT ||--|{ PAYMENT_ITEM : itemizes
    ORDER_ITEM ||--o| PAYMENT_ITEM : settles
    PAYMENT_ITEM o|--o| CASH_ENTRY : creates_income
    PAYMENT ||--o| REFUND : permits
    REFUND o|--|| CASH_ENTRY : creates_refund_entry
    ESTABLISHMENT ||--o{ INVENTORY_CATEGORY : organizes
    INVENTORY_CATEGORY ||--o{ INVENTORY_PRODUCT : has
    INVENTORY_PRODUCT ||--o{ INVENTORY_MOVEMENT : records
    PAYMENT {
        uuid id PK
        uuid tab_id FK "Required for table payments"
        uuid order_id FK "Required for counter and table pre-preparation"
        uuid confirmed_by FK
        decimal total
        string payment_method
        string transaction_reference "Optional reconciliation reference"
        datetime paid_at
        string confirmation_key UK
    }
    PAYMENT_ITEM {
        uuid id PK
        uuid payment_id FK
        uuid order_item_id FK, UK
        decimal amount_paid
    }
    REFUND {
        uuid id PK
        uuid payment_id FK, UK
        uuid recorded_by FK
        decimal amount
        string reason
        datetime recorded_at
    }
    CASH_ENTRY {
        uuid id PK
        uuid establishment_id FK
        uuid payment_item_id FK, UK "Sales income only"
        uuid refund_id FK, UK "Refund only"
        uuid author_id FK
        string type
        decimal amount
        string description
        string receipt_reference "Optional"
        datetime recorded_at
    }
    INVENTORY_CATEGORY {
        uuid id PK
        uuid establishment_id FK
        string name
    }
    INVENTORY_PRODUCT {
        uuid id PK
        uuid category_id FK
        string name
    }
    INVENTORY_MOVEMENT {
        uuid id PK
        uuid product_id FK
        uuid author_id FK
        string type
        decimal quantity
        datetime recorded_at
    }
```

- O estabelecimento configura o modo de cobrança do balcão em `counter_payment_mode`. O pedido registra o modo aplicado na criação. No balcão, o pagamento abrange um pedido nas duas modalidades. Para mesa, abrange um pedido no pré-preparo e a comanda no pós-preparo. Se um pagamento referencia pedido e comanda, o pedido deve pertencer à comanda. A baixa já registrada é reutilizada em novas tentativas.
- Pedidos de valor zero não geram recebimento ou entrada no caixa. Cada item cobrado tem no máximo uma apropriação de pagamento. O estorno gera uma devolução integral vinculada e preserva a entrada original. Reembolso parcial permanece em aberto.
- Despesas usam o lançamento de caixa sem vínculo com item pago ou estorno e conservam o autor. O estoque tem saldo derivado dos movimentos manuais. Sem vínculo de baixa automática entre produto de estoque e item do cardápio nesta versão.
- O histórico da venda usa as entidades operacionais. Conserva o canal, os itens e preços registrados, descontos, total, entrega, pagamento e estorno. A referência de transação é usada quando necessária à conciliação. Dados de comprador exigidos por obrigação fiscal permanecem no registro fiscal com acesso restrito e prazo aplicável.
- Painéis e relatórios consultam pedidos, pagamentos, caixa e movimentos por período. A arquitetura pode acrescentar projeções de leitura quando houver necessidade demonstrada.

A calculadora de divisão está disponível para mesa e balcão, no pré e no pós-preparo. Usa o saldo a pagar em centavos e um número inteiro positivo de pessoas. Os centavos restantes são distribuídos de modo que a soma das partes corresponda ao total. A consulta mantém uma única baixa integral e dispensa a gravação do número informado e das parcelas simuladas.

## 5. Dados temporários e purga

```mermaid
erDiagram
    TAB o|--o| TEMPORARY_CUSTOMER_DATA : contextualizes
    ORDER o|--o| TEMPORARY_CUSTOMER_DATA : contextualizes
    TAB o|--o| CUSTOMER_DATA_PURGE_JOB : triggers
    ORDER o|--o| CUSTOMER_DATA_PURGE_JOB : triggers
    CUSTOMER_DATA_PURGE_JOB ||--o{ PURGE_SERVICE_RESULT : tracks
    TEMPORARY_CUSTOMER_DATA {
        uuid id PK
        uuid tab_id FK, UK "Table service only"
        uuid order_id FK, UK "Counter service only"
        string normalized_phone
        string first_name "Optional"
        string last_name "Optional"
        date birth_date "When collected"
    }
    CUSTOMER_DATA_PURGE_JOB {
        uuid id PK
        uuid tab_id FK, UK "Table closure only"
        uuid order_id FK, UK "Counter settlement or closure"
        string trigger_reason "Controlled closure, settlement, cancellation or migration code"
        string status
        int attempt_count
        datetime triggered_at
        datetime started_at "Optional"
        datetime completed_at "Optional"
    }
    PURGE_SERVICE_RESULT {
        uuid purge_job_id PK, FK
        string service_code PK
        string data_categories "Category codes only"
        string status
        int attempt_count
        int processed_record_count
        int deleted_record_count
        string failure_code "Optional controlled code"
        datetime started_at "Optional"
        datetime last_attempt_at "Optional"
        datetime completed_at "Optional"
    }
```

- Cada registro temporário tem exatamente um contexto, comanda de mesa ou pedido de balcão. O telefone é obrigatório para abertura de comanda e para lançamento de balcão pelo atendente. A unicidade de comanda ativa por mesa e telefone é revalidada na abertura, inclusive em concorrência.
- O disparo durável da purga é gravado na mesma transação do encerramento ou exclusão da comanda, ou da baixa do pedido de balcão. No pré-preparo de mesa, a baixa de um pedido mantém os dados temporários enquanto a comanda estiver aberta. Sem baixa no balcão, o encerramento sem cobrança ou o cancelamento definitivo dispara a purga. Tarefas operacionais referenciam exatamente uma comanda ou um pedido de balcão. A tarefa de purga inicial tem motivo próprio e dispensa vínculo com comanda ou pedido.
- O orquestrador impede novo uso dos dados após o gatilho, repete etapas de exclusão idempotentes em caso de falha e marca conclusão após verificar os serviços e as cópias operacionais aplicáveis. O histórico operacional não referencia o registro temporário.
- Cada resultado é único por tarefa e serviço. O orquestrador atualiza o mesmo registro nas novas tentativas, registra falhas com códigos controlados e mantém a tarefa em aberto até a conclusão de todos os serviços aplicáveis. A trilha guarda categorias, contagens e metadados operacionais, sem valores apagados, identificadores do cadastro do cliente ou mensagens de erro brutas.
- A migração para este modelo inclui purga dos cadastros históricos e seus vínculos. A evidência da purga inicial inclui totais por serviço e falhas pendentes. Após restaurar um backup, os procedimentos de implantação reaplicam as purgas antes de disponibilizar os dados restaurados. Para atendimentos ainda ativos, migram apenas os dados temporários necessários à conclusão. Pedidos de balcão e o link público continuam operando após a exclusão dos dados pessoais.

**Fronteiras propostas:** Os fluxos de atendimento usam dados temporários por contexto operacional. O núcleo operacional mantém equipe, catálogo, mesas, comandas, pedidos, pagamentos e estoque. As cardinalidades e o isolamento por estabelecimento devem ser verificados no desenho físico, inclusive onde o estabelecimento é inferido por uma entidade pai.
