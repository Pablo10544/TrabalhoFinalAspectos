package delivery.catalogo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.comum.Dinheiro;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class ProdutoTest {
    @Test
    @DisplayName("produto representa uma unidade do próprio SKU")
    void produtoRepresentaUmaUnidadeDoProprioSku() {
        Produto produto = lanche();
        assertEquals(java.util.Map.of("LANCHE", 1), produto.unidades());
        assertThrows(UnsupportedOperationException.class, () -> produto.unidades().put("LANCHE", 2));
    }

    @Test
    @DisplayName("normaliza preço e permite produto gratuito")
    void normalizaPrecoEPermiteProdutoGratuito() {
        assertEquals(new BigDecimal("2.35").setScale(2), new Produto("P", "Produto", Dinheiro.valor("2.345")).preco());
        assertEquals(new BigDecimal("0.00").setScale(2), new Produto("P", "Brinde", Dinheiro.ZERO).preco());
    }

    @Test
    @DisplayName("rejeita identificação vazia e preço negativo")
    void rejeitaIdentificacaoVaziaEPrecoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Produto(" ", "Nome", Dinheiro.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Produto("P", " ", Dinheiro.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Produto("P", "Nome", new java.math.BigDecimal("-1")));
    }

    @Test
    @DisplayName("clone preserva dados sem reutilizar a instância")
    void clonePreservaDadosSemReutilizarAInstancia() {
        Produto original = lanche();
        Produto copia = original.clone();
        assertTrue(original != copia);
        assertEquals(original.getCodigo(), copia.getCodigo());
        assertEquals(original.getNome(), copia.getNome());
        assertEquals(original.preco(), copia.preco());
    }

}
