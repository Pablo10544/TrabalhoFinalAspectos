package delivery.promocao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import java.math.BigDecimal;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class CalculadoraDescontoTest {
    @Test
    @DisplayName("estratégia pode ser substituída em tempo de execução")
    void estrategiaPodeSerSubstituidaEmTempoDeExecucao() {
        CalculadoraDesconto calculadora = new CalculadoraDesconto(new DescontoFidelidade());
        Pedido p = pedido(VIP, combo());
        assertEquals(new BigDecimal("1.65").setScale(2), calculadora.calcular(p));
        calculadora.setEstrategia(new DescontoCupom(new BigDecimal("0.10"), Dinheiro.ZERO, true));
        assertEquals(new BigDecimal("3.30").setScale(2), calculadora.calcular(p));
    }

    @Test
    @DisplayName("normaliza o retorno e rejeita desconto negativo da estratégia")
    void normalizaORetornoERejeitaDescontoNegativoDaEstrategia() {
        CalculadoraDesconto calculadora = new CalculadoraDesconto(p -> new BigDecimal("0.105"));
        assertEquals(new BigDecimal("0.11").setScale(2), calculadora.calcular(pedido(lanche())));
        calculadora.setEstrategia(p -> new BigDecimal("-1"));
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(pedido(lanche())));
    }

    @Test
    @DisplayName("estratégia nula é rejeitada sem perder a anterior")
    void estrategiaNulaERejeitadaSemPerderAAnterior() {
        CalculadoraDesconto calculadora = new CalculadoraDesconto(p -> Dinheiro.ZERO);
        assertThrows(NullPointerException.class, () -> calculadora.setEstrategia(null));
        assertEquals(new BigDecimal("0").setScale(2), calculadora.calcular(pedido(lanche())));
    }

}
