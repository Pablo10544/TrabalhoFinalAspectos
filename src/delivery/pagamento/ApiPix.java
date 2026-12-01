package delivery.pagamento;

import java.math.BigDecimal;
import java.util.UUID;

/** Simulação local de uma API externa; não movimenta dinheiro real. */
public final class ApiPix {
    private final boolean disponivel;
    private int chamadas;
    public ApiPix() { this(true); }
    public ApiPix(boolean disponivel) { this.disponivel = disponivel; }
    public String gerarCobranca(BigDecimal valor) {
        chamadas++;
        if (valor.signum() < 0) throw new IllegalArgumentException("Cobrança negativa.");
        if (!disponivel) throw new IllegalStateException("PIX indisponível.");
        return "PIX-" + UUID.randomUUID();
    }
    public int getChamadas() { return chamadas; }
}
