# ERP em Java — Programação com Objetos

Projeto da cadeira **Programação com Objetos (PO)** da Licenciatura em Engenharia Informática e de Computadores (LEIC-A), Instituto Superior Técnico.

| | |
|---|---|
| **Semestre** | 1.º semestre de 2026/2027 |
| **Entregas** | Diagramas UML: 15 de outubro de 2026 · Entrega intercalar: 19 de novembro de 2026 · Entrega final: 15 de dezembro de 2026 |
| **Grupo** | Pedro Sampaio Vaz e Vasco Lopes |
| **Linguagem** | Java |

## O que faz

Uma aplicação de gestão empresarial (ERP) com interface de texto, que gere:

- **empresas** fornecedoras e o stock que cada uma fornece de cada produto;
- **clientes**;
- **produtos** nacionais e importados, com categorias e modalidades de transporte;
- **cestos de compras**, compras e encomendas, com estratégias de divisão em várias encomendas (por exemplo, por prazo de entrega);
- **serviços adicionais** nas encomendas, como embrulho ou cartão de oferta;
- **notificações** aos clientes quando há entregas;
- pesquisa de produtos por nome, categoria ou origem;
- avanço da data do sistema, importação de dados de ficheiro e gravação e abertura do estado da aplicação (serialização).

## Organização

- [`erp-core/`](erp-core/): domínio da aplicação (`Erp`, `ErpManager`, `Company`, `Client`, `Product`, `Supply`, `Basket`, `Purchase`, `Order`, …)
- [`erp-app/`](erp-app/): comandos e menus da interface, um por cada operação (`DoRegisterCompany`, `DoShowProducts`, …)
- [`uml/`](uml/): diagramas de classes manuscritos da primeira entrega

## Destaques de desenho

- **Herança e classes abstratas:** `Product` é abstrata, com as subclasses `NationalProduct` e `ImportedProduct`.
- **Padrão Visitor** (`EntityVisitor`): apresenta empresas e produtos sem pôr código de interface no domínio.
- **Padrão Strategy** para os critérios de pesquisa (`SearchCriterion`, com `ByName`, `ByCategory` e `ByOrigin`).
- **Padrão Decorator** nos serviços adicionais (`AdditionalService`, com `Wrap` e `GiftCard`): cada serviço acrescenta o seu custo e tempo aos anteriores.
- **Padrão Strategy** também na divisão do cesto em encomendas (`SplitStrategy`, com `SingleOrder` e `ByDeadline`).
- **Padrão Observer** nas notificações de entrega (`NotificationSubject`, `DeliveryObserver`), com métodos de entrega configuráveis (`NotificationMethod`).
- Separação estrita entre o núcleo (`erp-core`) e a interação com o utilizador (`erp-app`).

## Compilar

O projeto usa a biblioteca de interface `po-uilib`, fornecida pelo corpo docente e não incluída aqui:

```bash
export CLASSPATH=/caminho/para/po-uilib.jar:$PWD/erp-core/src:$PWD/erp-app/src
make
```

O esqueleto inicial do projeto (primeiros commits) foi fornecido pelo corpo docente.
