package delivery.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import delivery.comum.Dinheiro;
import delivery.pedido.ModalidadeEntrega;
import java.math.BigDecimal;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class ConfiguracaoDeliveryTest {
    @Test
    @DisplayName("configuração customizada aplica fretes por modalidade")
    void configuracaoCustomizadaAplicaFretesPorModalidade() {
        ConfiguracaoDelivery config = new ConfiguracaoDelivery(Dinheiro.valor("3.50"), Dinheiro.valor("8.75"), Dinheiro.valor("100"));
        assertEquals(new BigDecimal("3.50").setScale(2), config.frete(ModalidadeEntrega.PADRAO));
        assertEquals(new BigDecimal("8.75").setScale(2), config.frete(ModalidadeEntrega.EXPRESS));
    }

    @Test
    @DisplayName("configurações independentes não compartilham estado")
    void configuracoesIndependentesNaoCompartilhamEstado() {
        ConfiguracaoDelivery customizada = new ConfiguracaoDelivery(Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.valor("10"));
        assertEquals(new BigDecimal("0").setScale(2), customizada.fretePadrao());
        assertEquals(new BigDecimal("6").setScale(2), ConfiguracaoDelivery.padrao().fretePadrao());
    }

    @Test
    @DisplayName("rejeita frete ou limite negativo")
    void rejeitaFreteOuLimiteNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoDelivery(new BigDecimal("-1"), Dinheiro.ZERO, Dinheiro.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoDelivery(Dinheiro.ZERO, Dinheiro.ZERO, new BigDecimal("-1")));
    }

}
