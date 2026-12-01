package delivery.pagamento;

import delivery.pedido.Pedido;
import java.util.Objects;

public final class CartaoAdapter implements GatewayPagamento {
    private final ApiCartao api;
    public CartaoAdapter(ApiCartao api) { this.api = Objects.requireNonNull(api); }
    public Resultado pagar(Pedido pedido) {
        String transacao = api.autorizar(pedido.getTotal());
        return transacao == null ? Resultado.recusa("Cartão recusado.")
                : new Resultado(true, transacao, "Cartão autorizado (simulado)");
    }
}
