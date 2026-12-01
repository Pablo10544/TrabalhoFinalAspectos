
## Padrões implementados

| Padrão | Classes principais | Aplicação no backend |
| --- | --- | --- |
| Builder | `PedidoBuilder` | Monta um pedido com os dados obrigatórios e rejeita pedidos sem produtos. |
| Prototype | `ItemCatalogo.clone`, `Produto`, `Categoria`, `AdicionalProduto` | Copia profundamente combos personalizados para snapshots e pedidos independentes. |
| Factory Method | `FabricaGateway`, `FabricaPix`, `FabricaCartao` | Escolhe o adaptador de pagamento e envolve o gateway com o proxy. |
| Composite | `ItemCatalogo`, `Produto`, `Categoria` | Trata produtos e combos aninhados de forma uniforme para preço e demanda de estoque. |
| Decorator | `ProdutoDecorator`, `AdicionalProduto` | Empilha adicionais sem criar uma subclasse de produto por combinação. |
| Adapter | `PixAdapter`, `CartaoAdapter` | Converte APIs com contratos diferentes para `GatewayPagamento`. |
| Proxy | `GatewayProxy` | Controla o estado permitido para cobrança e guarda aprovações por ID do pedido. |
| Facade | `CheckoutFacade` | Expõe a finalização do carrinho como um caso de uso único. |
| Command | `Comando`, `AdicionarItem`, `RemoverItem`, `PainelCarrinho` | Encapsula alterações do carrinho e mantém um histórico de execução. |
| Memento | `Carrinho`, `CarrinhoMemento`, `Historico` | Restaura o estado anterior sem expor o conteúdo do snapshot ao invocador. |
| Strategy | `DescontoStrategy`, `DescontoCupom`, `DescontoFidelidade`, `CalculadoraDesconto` | Permite trocar a política de desconto sem modificar o checkout. |
| Chain of Responsibility | `ValidadorPedido`, `ValidadorEstoque`, `ValidadorEndereco`, `ValidadorFraude` | Executa validações encadeadas e interrompe na primeira falha. |
| Template Method | `ProcessadorPedido`, `ProcessadorPadrao`, `ProcessadorExpress` | Fixa a sequência de processamento e especializa a preparação da entrega. |
| State | `Pedido`, `Criado`, `Pago`, `EmRota`, `Entregue`, `Cancelado` | Cada estado determina as transições e operações permitidas. |
| Observer | `PedidoObserver`, `CentralOperacoes`, `RegistroPedidoObserver` | Reage às mudanças de estado sem acoplar o pedido aos consumidores. |
| Mediator | `CentralOperacoes`, `EstoqueService`, `EntregaService`, `NotificacaoService` | Coordena reserva, despacho, conclusão e notificações entre os serviços. |

Os padrões se combinam em fluxos concretos: Command usa Memento; Composite e Decorator usam Prototype para criar snapshots; Facade chama o Template Method e a cadeia de validação; Factory Method fornece Adapter protegido por Proxy; State dispara Observer e o Mediator coordena os serviços.

Interpreter, Flyweight, Iterator, Visitor, Bridge, Abstract Factory e Singleton foram omitidos para manter o escopo adequado. As regras de cupom são simples, coleções Java atendem às consultas e a configuração pode ser passada aos serviços. Os componentes de interface do UML também foram omitidos, conforme o escopo exclusivamente de backend.

## Diagramas do projeto

Visões separadas por responsabilidade, com espaçamento reduzido e sem molduras de pacotes. Classes sem membros próprios aparecem apenas com o nome, sem compartimentos vazios.

### Integração dos serviços

```mermaid
%%{init: {"theme":"neutral","look":"classic","flowchart":{"nodeSpacing":18,"rankSpacing":28,"diagramPadding":6}}}%%
flowchart TB
    Carrinho --> CheckoutFacade
    CheckoutFacade --> Pedido
    CheckoutFacade --> ProcessadorPedido
    ProcessadorPedido --> Validadores["Cadeia de validação"]
    ProcessadorPedido --> Gateway["Gateway de pagamento"]
    ProcessadorPedido --> CentralOperacoes
    Pedido -->|"mudanças de estado"| CentralOperacoes
    CentralOperacoes --> EstoqueService
    CentralOperacoes --> EntregaService
    CentralOperacoes --> NotificacaoService
```

### Catálogo e personalizações

Composite, Decorator e Prototype para produtos, combos e adicionais.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class ItemCatalogo {
        <<interface>>
        +preco() BigDecimal
        +unidades() Map
        +clone() ItemCatalogo
    }
    class Produto {
        -String codigo
        -String nome
        -BigDecimal preco
    }
    class Categoria {
        -List~ItemCatalogo~ filhos
        +adicionar(item)
        +remover(item)
        +clone() Categoria
    }
    class ProdutoDecorator {
        <<abstract>>
        #ItemCatalogo item
        +clone() ProdutoDecorator
    }
    class AdicionalProduto

    ProdutoDecorator <|-- AdicionalProduto
    ItemCatalogo <|.. Categoria
    ItemCatalogo <|.. Produto
    ItemCatalogo <|.. ProdutoDecorator
    Categoria o-- "0..*" ItemCatalogo : filhos
    ProdutoDecorator --> "1" ItemCatalogo : envolve
```

### Carrinho e desfazer

Command e Memento registram alterações e permitem restaurar o estado anterior.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class PainelCarrinho {
        +executar(comando)
        +desfazer()
    }
    class Historico {
        -Deque~Comando~ comandos
        +registrar(comando)
        +desfazer()
    }
    class Comando {
        <<interface>>
        +executar()
        +desfazer()
    }
    class ComandoCarrinho {
        <<abstract>>
        #Carrinho carrinho
        -CarrinhoMemento anterior
        #alterar()
    }
    class AdicionarItem
    class RemoverItem
    class Carrinho {
        -List~ItemCatalogo~ itens
        +salvar() CarrinhoMemento
        +restaurar(memento)
    }
    class CarrinhoMemento {
        -List~ItemCatalogo~ snapshot
    }

    ComandoCarrinho <|-- AdicionarItem
    Comando <|.. ComandoCarrinho
    ComandoCarrinho <|-- RemoverItem
    Carrinho ..> CarrinhoMemento
    ComandoCarrinho --> Carrinho
    ComandoCarrinho --> CarrinhoMemento : anterior
    PainelCarrinho *-- Historico
    PainelCarrinho ..> Comando
    Historico --> "0..*" Comando
```

### Checkout e validação

Facade inicia o caso de uso; Template Method fixa a sequência; os validadores formam a cadeia.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class CheckoutFacade {
        +finalizar(carrinho, cliente, endereco) Pedido
    }
    class PedidoBuilder {
        +comCliente(cliente)
        +comItens(itens)
        +build() Pedido
    }
    class ProcessadorPedido {
        <<abstract>>
        +processar(pedido)
        #validar(pedido)
        #pagar(pedido)
        #prepararEntrega(pedido)
    }
    class ProcessadorPadrao
    class ProcessadorExpress
    class ValidadorPedido {
        <<abstract>>
        -ValidadorPedido proximo
        +setProximo(validador)
        +validar(pedido) boolean
    }
    class ValidadorEstoque
    class ValidadorEndereco
    class ValidadorFraude
    class ValidacaoException

    ProcessadorPedido <|-- ProcessadorExpress
    ProcessadorPedido <|-- ProcessadorPadrao
    ValidadorPedido <|-- ValidadorEndereco
    ValidadorPedido <|-- ValidadorEstoque
    ValidadorPedido <|-- ValidadorFraude
    CheckoutFacade ..> PedidoBuilder
    CheckoutFacade --> ProcessadorPedido : processa
    ProcessadorPedido --> ValidadorPedido : valida
    ValidadorPedido --> "0..1" ValidadorPedido : próximo
    ValidadorPedido ..> ValidacaoException : falha
```

### Pagamentos

Factory Method seleciona o Adapter; Proxy protege o gateway e evita cobranças repetidas.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class FabricaGateway {
        <<abstract>>
        +obterGateway() GatewayPagamento
        #criarGateway() GatewayPagamento
    }
    class FabricaPix
    class FabricaCartao
    class GatewayPagamento {
        <<interface>>
        +pagar(pedido) Resultado
    }
    class GatewayProxy {
        -GatewayPagamento real
        +pagar(pedido) Resultado
    }
    class PixAdapter
    class CartaoAdapter
    class ApiPix {
        +gerarCobranca(valor) String
    }
    class ApiCartao {
        +autorizar(valor) String
    }
    class Resultado {
        <<record>>
        +boolean aprovado
        +String transacao
        +String mensagem
    }

    GatewayPagamento <|.. CartaoAdapter
    FabricaGateway <|-- FabricaCartao
    FabricaGateway <|-- FabricaPix
    GatewayPagamento <|.. GatewayProxy
    GatewayPagamento <|.. PixAdapter
    FabricaGateway --> GatewayPagamento : gateway protegido
    FabricaGateway ..> GatewayProxy
    FabricaPix ..> PixAdapter
    FabricaCartao ..> CartaoAdapter
    GatewayProxy --> GatewayPagamento : delega ao real
    PixAdapter --> ApiPix : adapta
    CartaoAdapter --> ApiCartao : adapta
    GatewayPagamento ..> Resultado
```

### Pedido e estados

State controla as transições e Observer publica cada mudança do pedido.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class Pedido {
        -EstadoPedido estado
        +avancar()
        +cancelar()
        +notificar()
    }
    class EstadoPedido {
        <<interface>>
        +avancar(pedido)
        +cancelar(pedido)
    }
    class Criado
    class Pago
    class EmRota
    class Entregue
    class Cancelado
    class PedidoObserver {
        <<interface>>
        +atualizar(pedido)
    }

    EstadoPedido <|.. Cancelado
    EstadoPedido <|.. Criado
    EstadoPedido <|.. EmRota
    EstadoPedido <|.. Entregue
    EstadoPedido <|.. Pago
    Pedido *-- EstadoPedido : estado atual
    Pedido --> "0..*" PedidoObserver : observadores
```

### Dados do pedido

Dados da compra e configuração de entrega.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
class Pedido {
        -BigDecimal subtotal
        -BigDecimal desconto
        -BigDecimal frete
    }
    class Cliente {
        <<record>>
        +String id
        +boolean vip
    }
    class Endereco {
        <<record>>
        +String rua
        +String numero
        +String cep
    }
    class ModalidadeEntrega {
        <<enumeration>>
        PADRAO
        EXPRESS
    }
    class ConfiguracaoDelivery {
        <<record>>
        +BigDecimal fretePadrao
        +BigDecimal freteExpress
        +BigDecimal limiteAntifraude
    }
    Pedido --> Cliente
    Pedido --> Endereco
    Pedido --> ModalidadeEntrega
    ConfiguracaoDelivery ..> ModalidadeEntrega : frete
```

### Descontos e valores monetários

Strategy troca a política de desconto; Dinheiro normaliza os valores em BigDecimal.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
class CalculadoraDesconto {
        +setEstrategia(estrategia)
        +calcular(pedido) BigDecimal
    }
    class DescontoStrategy {
        <<interface>>
        +calcular(pedido) BigDecimal
    }
    class DescontoCupom
    class DescontoFidelidade
    class Dinheiro {
        +normalizar(valor) BigDecimal
        +percentual(base, taxa) BigDecimal
    }
    CalculadoraDesconto --> DescontoStrategy
    CalculadoraDesconto ..> Dinheiro
    DescontoStrategy <|.. DescontoCupom
    DescontoStrategy <|.. DescontoFidelidade
```

### Operações e notificações

Mediator coordena estoque, entrega e notificações; observadores recebem as mudanças.

```mermaid
%%{init: {"theme":"neutral","look":"classic","themeVariables":{"fontSize":"14px"},"class":{"hideEmptyMembersBox":true,"nodeSpacing":12,"rankSpacing":20,"diagramPadding":4}}}%%
classDiagram
    direction TB
    class PedidoObserver {
        <<interface>>
        +atualizar(pedido)
    }
    class CentralOperacoes {
        +coordenar(pedido)
        +receberEvento(origem, evento)
    }
    class RegistroPedidoObserver
    class EstoqueService {
        +reservar(pedido)
        +liberar(pedido)
        +concluir(pedido)
    }
    class EntregaService {
        +preparar(pedido, prazo)
        +despachar(pedido)
    }
    class NotificacaoService {
        +notificar(pedido)
    }
    class CanalNotificacao {
        <<interface>>
        +transmitir(mensagem)
    }
    class PushCanal
    class EmailCanal

    CanalNotificacao <|.. EmailCanal
    CanalNotificacao <|.. PushCanal
    PedidoObserver <|.. CentralOperacoes
    PedidoObserver <|.. RegistroPedidoObserver
    CentralOperacoes --> EstoqueService
    CentralOperacoes --> EntregaService
    CentralOperacoes --> NotificacaoService
    NotificacaoService --> CanalNotificacao
```

Legenda: `<|--` herança, `<|..` realização de interface, `*--` composição, `o--` agregação, `-->` associação e `..>` dependência. `+` indica operação pública; `#`, protegida. Classes repetidas em visões diferentes representam o mesmo tipo.
