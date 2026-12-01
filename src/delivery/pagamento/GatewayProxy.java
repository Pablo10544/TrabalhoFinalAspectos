package delivery.pagamento;

import delivery.pedido.Criado;
import delivery.pedido.Pedido;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Proxy: protege o acesso e evita uma segunda cobrança para o mesmo pedido. */
public final class GatewayProxy implements GatewayPagamento {
    private record Cobranca(BigDecimal total, Resultado resultado) { }
    private final GatewayPagamento real;
    private final Map<String, Cobranca> aprovados = new HashMap<>();
    public GatewayProxy(GatewayPagamento real) { this.real = Objects.requireNonNull(real); }
    public synchronized Resultado pagar(Pedido pedido) {
        Cobranca anterior = aprovados.get(pedido.getId());
        if (anterior != null) {
            if (anterior.total().compareTo(pedido.getTotal()) != 0)
                throw new IllegalStateException("Valor alterado após a cobrança.");
            return anterior.resultado();
        }
        if (!(pedido.getEstado() instanceof Criado) || pedido.isPagamentoConfirmado())
            throw new IllegalStateException("Estado inválido para cobrança.");
        Resultado resultado = Objects.requireNonNull(real.pagar(pedido));
        if (resultado.aprovado()) aprovados.put(pedido.getId(), new Cobranca(pedido.getTotal(), resultado));
        return resultado;
    }
}
