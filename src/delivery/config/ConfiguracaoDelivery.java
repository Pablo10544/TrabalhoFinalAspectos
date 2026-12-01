package delivery.config;

import delivery.comum.Dinheiro;
import delivery.pedido.ModalidadeEntrega;
import java.math.BigDecimal;

/** Configuração imutável e injetável, sem estado global. */
public record ConfiguracaoDelivery(BigDecimal fretePadrao, BigDecimal freteExpress, BigDecimal limiteAntifraude) {
    public ConfiguracaoDelivery {
        fretePadrao = Dinheiro.normalizar(fretePadrao);
        freteExpress = Dinheiro.normalizar(freteExpress);
        limiteAntifraude = Dinheiro.normalizar(limiteAntifraude);
    }
    public static ConfiguracaoDelivery padrao() {
        return new ConfiguracaoDelivery(Dinheiro.valor("6.00"), Dinheiro.valor("12.00"), Dinheiro.valor("5000.00"));
    }
    public BigDecimal frete(ModalidadeEntrega modalidade) {
        return modalidade == ModalidadeEntrega.EXPRESS ? freteExpress : fretePadrao;
    }
}
