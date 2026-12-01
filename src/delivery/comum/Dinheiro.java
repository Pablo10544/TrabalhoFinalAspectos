package delivery.comum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class Dinheiro {
    public static final BigDecimal ZERO = new BigDecimal("0.00");
    private Dinheiro() { }
    public static BigDecimal valor(String valor) {
        return normalizar(new BigDecimal(valor));
    }
    public static BigDecimal normalizar(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor monetário deve ser não negativo.");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
    public static BigDecimal percentual(BigDecimal base, BigDecimal taxa) {
        if (taxa == null || taxa.signum() < 0 || taxa.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Percentual deve estar entre 0 e 1.");
        }
        return normalizar(base.multiply(taxa));
    }
    public static String formatar(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }
}
