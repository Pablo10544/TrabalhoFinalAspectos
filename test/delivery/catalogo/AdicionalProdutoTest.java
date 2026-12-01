package delivery.catalogo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import delivery.comum.Dinheiro;
import java.math.BigDecimal;
import java.util.Map;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class AdicionalProdutoTest {
    @Test
    @DisplayName("adicionais empilhados somam preço e preservam SKU base")
    void adicionaisEmpilhadosSomamPrecoEPreservamSkuBase() {
        ItemCatalogo item = new AdicionalProduto(new AdicionalProduto(lanche(), "queijo", Dinheiro.valor("3")),
                "molho", Dinheiro.valor("2"));
        assertEquals(new BigDecimal("30").setScale(2), item.preco());
        assertEquals(Map.of("LANCHE", 1), item.unidades());
        assertTrue(item.getNome().contains("queijo") && item.getNome().contains("molho"));
    }

    @Test
    @DisplayName("adicional sobre combo preserva demanda de todos os produtos")
    void adicionalSobreComboPreservaDemandaDeTodosOsProdutos() {
        ItemCatalogo item = new AdicionalProduto(combo(), "molho", Dinheiro.valor("2"));
        assertEquals(new BigDecimal("35").setScale(2), item.preco());
        assertEquals(Map.of("LANCHE", 1, "BEBIDA", 1), item.unidades());
    }

    @Test
    @DisplayName("clone de adicional isola categoria envolvida")
    void cloneDeAdicionalIsolaCategoriaEnvolvida() {
        Categoria origem = combo();
        AdicionalProduto item = new AdicionalProduto(origem, "queijo", Dinheiro.valor("3"));
        AdicionalProduto copia = item.clone();
        origem.adicionar(lanche());
        assertEquals(new BigDecimal("36").setScale(2), copia.preco());
        assertEquals(new BigDecimal("61").setScale(2), item.preco());
        assertTrue(copia.getItem() != item.getItem());
    }

    @Test
    @DisplayName("rejeita adicional sem nome, item nulo e acréscimo negativo")
    void rejeitaAdicionalSemNomeItemNuloEAcrescimoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new AdicionalProduto(lanche(), " ", Dinheiro.ZERO));
        assertThrows(NullPointerException.class, () -> new AdicionalProduto(null, "extra", Dinheiro.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new AdicionalProduto(lanche(), "extra", new BigDecimal("-1")));
    }

}
