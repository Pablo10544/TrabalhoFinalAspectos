package delivery.validacao;

import delivery.config.ConfiguracaoDelivery;
import delivery.pedido.Pedido;
import java.util.Objects;

public final class ValidadorFraude extends ValidadorPedido {
    private final ConfiguracaoDelivery config;
    public ValidadorFraude(ConfiguracaoDelivery config) { this.config = Objects.requireNonNull(config); }
    protected void verificar(Pedido pedido) {
        if (pedido.getTotal().compareTo(config.limiteAntifraude()) > 0)
            throw new ValidacaoException("Pedido excede o limite do antifraude simulado.");
    }
}
