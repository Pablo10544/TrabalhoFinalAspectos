package delivery.promocao;

import delivery.pedido.Pedido;
import java.math.BigDecimal;

@FunctionalInterface
public interface DescontoStrategy { BigDecimal calcular(Pedido pedido); }
