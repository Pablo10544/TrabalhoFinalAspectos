package delivery.promocao;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import java.math.BigDecimal;

public final class DescontoFidelidade implements DescontoStrategy {
    public BigDecimal calcular(Pedido pedido) {
        return pedido.getCliente().vip()
                ? Dinheiro.percentual(pedido.getSubtotal(), new BigDecimal("0.05")) : Dinheiro.ZERO;
    }
}
