package delivery.promocao;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import java.math.BigDecimal;
import java.util.Objects;

public final class CalculadoraDesconto {
    private DescontoStrategy estrategia;
    public CalculadoraDesconto(DescontoStrategy estrategia) { setEstrategia(estrategia); }
    public void setEstrategia(DescontoStrategy estrategia) { this.estrategia = Objects.requireNonNull(estrategia); }
    public BigDecimal calcular(Pedido pedido) { return Dinheiro.normalizar(estrategia.calcular(pedido)); }
}
