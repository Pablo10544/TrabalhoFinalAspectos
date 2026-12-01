package delivery.promocao;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import java.math.BigDecimal;

/** Strategy de cupom com valor mínimo e elegibilidade VIP opcionais. */
public final class DescontoCupom implements DescontoStrategy {
    private final BigDecimal percentual;
    private final BigDecimal pedidoMinimo;
    private final boolean somenteVip;
    public DescontoCupom(BigDecimal percentual, BigDecimal pedidoMinimo, boolean somenteVip) {
        Dinheiro.percentual(Dinheiro.ZERO, percentual);
        this.percentual = percentual;
        this.pedidoMinimo = Dinheiro.normalizar(pedidoMinimo);
        this.somenteVip = somenteVip;
    }
    public BigDecimal calcular(Pedido pedido) {
        boolean elegivel = pedido.getSubtotal().compareTo(pedidoMinimo) >= 0
                && (!somenteVip || pedido.getCliente().vip());
        return elegivel ? Dinheiro.percentual(pedido.getSubtotal(), percentual) : Dinheiro.ZERO;
    }
}
