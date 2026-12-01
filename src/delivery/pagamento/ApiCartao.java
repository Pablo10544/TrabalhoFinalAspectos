package delivery.pagamento;

import java.math.BigDecimal;
import java.util.UUID;

/** Outra API, com contrato diferente, adaptada ao mesmo gateway. */
public final class ApiCartao {
    private final boolean autorizado;
    private int chamadas;
    public ApiCartao() { this(true); }
    public ApiCartao(boolean autorizado) { this.autorizado = autorizado; }
    public String autorizar(BigDecimal valor) {
        chamadas++;
        if (valor.signum() < 0) throw new IllegalArgumentException("Cobrança negativa.");
        return autorizado ? "CARD-" + UUID.randomUUID() : null;
    }
    public int getChamadas() { return chamadas; }
}
