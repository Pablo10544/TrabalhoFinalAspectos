package delivery.pagamento;

import delivery.pedido.Pedido;
import java.util.Objects;

public final class PixAdapter implements GatewayPagamento {
    private final ApiPix api;
    public PixAdapter(ApiPix api) { this.api = Objects.requireNonNull(api); }
    public Resultado pagar(Pedido pedido) {
        try { return new Resultado(true, api.gerarCobranca(pedido.getTotal()), "PIX confirmado (simulado)"); }
        catch (IllegalStateException e) { return Resultado.recusa(e.getMessage()); }
    }
}
