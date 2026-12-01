package delivery.comum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class DinheiroTest {
    @Test
    @DisplayName("arredonda fração de centavo por HALF_UP")
    void arredondaFracaoDeCentavoPorHalfUp() {
        assertEquals(new BigDecimal("0.11").setScale(2), Dinheiro.valor("0.105"));
        assertEquals(new BigDecimal("0.10").setScale(2), Dinheiro.valor("0.104"));
        assertEquals(2, Dinheiro.valor("1").scale());
    }

    @Test
    @DisplayName("soma decimal não acumula erro binário")
    void somaDecimalNaoAcumulaErroBinario() {
        assertEquals(new BigDecimal("0.30").setScale(2), Dinheiro.valor("0.10").add(Dinheiro.valor("0.20")));
    }

    @Test
    @DisplayName("aceita zero e rejeita valores negativos ou nulos")
    void aceitaZeroERejeitaValoresNegativosOuNulos() {
        assertEquals(new BigDecimal("0.00").setScale(2), Dinheiro.valor("0"));
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.valor("-0.001"));
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.normalizar(null));
    }

    @Test
    @DisplayName("percentual admite zero e cem por cento")
    void percentualAdmiteZeroECemPorCento() {
        assertEquals(new BigDecimal("0.00").setScale(2), Dinheiro.percentual(Dinheiro.valor("25"), BigDecimal.ZERO));
        assertEquals(new BigDecimal("25.00").setScale(2), Dinheiro.percentual(Dinheiro.valor("25"), BigDecimal.ONE));
    }

    @Test
    @DisplayName("percentual arredonda meio centavo")
    void percentualArredondaMeioCentavo() {
        assertEquals(new BigDecimal("0.01").setScale(2), Dinheiro.percentual(Dinheiro.valor("0.10"), new BigDecimal("0.05")));
    }

    @Test
    @DisplayName("percentual rejeita taxas fora do intervalo")
    void percentualRejeitaTaxasForaDoIntervalo() {
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.percentual(BigDecimal.TEN, new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.percentual(BigDecimal.TEN, new BigDecimal("1.01")));
        assertThrows(IllegalArgumentException.class, () -> Dinheiro.percentual(BigDecimal.TEN, null));
    }

}
