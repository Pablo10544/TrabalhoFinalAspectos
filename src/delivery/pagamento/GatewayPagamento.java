package delivery.pagamento;

import delivery.pedido.Pedido;

@FunctionalInterface
public interface GatewayPagamento { Resultado pagar(Pedido pedido); }
