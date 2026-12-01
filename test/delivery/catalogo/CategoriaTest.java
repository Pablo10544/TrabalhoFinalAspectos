package delivery.catalogo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.comum.Dinheiro;
import java.util.Map;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class CategoriaTest {
    @Test
    @DisplayName("categoria vazia tem preço e demanda zero")
    void categoriaVaziaTemPrecoEDemandaZero() {
        Categoria categoria = new Categoria("Vazia");
        assertEquals(new BigDecimal("0").setScale(2), categoria.preco());
        assertTrue(categoria.unidades().isEmpty());
    }

    @Test
    @DisplayName("combos aninhados acumulam preços e SKUs repetidos")
    void combosAninhadosAcumulamPrecosESkusRepetidos() {
        Categoria familia = new Categoria("Família");
        familia.adicionar(combo());
        familia.adicionar(lanche());
        assertEquals(new BigDecimal("58").setScale(2), familia.preco());
        assertEquals(Map.of("LANCHE", 2, "BEBIDA", 1), familia.unidades());
    }

    @Test
    @DisplayName("remoção atualiza preço e demanda")
    void remocaoAtualizaPrecoEDemanda() {
        Categoria categoria = new Categoria("Almoço");
        Produto produto = lanche();
        categoria.adicionar(produto);
        categoria.adicionar(bebida());
        categoria.remover(produto);
        assertEquals(new BigDecimal("8").setScale(2), categoria.preco());
        assertEquals(Map.of("BEBIDA", 1), categoria.unidades());
    }

    @Test
    @DisplayName("remover item ausente não altera categoria")
    void removerItemAusenteNaoAlteraCategoria() {
        Categoria categoria = combo();
        assertThrows(IllegalArgumentException.class, () -> categoria.remover(lanche()));
        assertEquals(new BigDecimal("33").setScale(2), categoria.preco());
    }

    @Test
    @DisplayName("rejeita ciclos diretos, indiretos e por decoradores")
    void rejeitaCiclosDiretosIndiretosEPorDecoradores() {
        Categoria a = new Categoria("A");
        Categoria b = new Categoria("B");
        a.adicionar(b);
        assertThrows(IllegalArgumentException.class, () -> a.adicionar(a));
        assertThrows(IllegalArgumentException.class, () -> b.adicionar(a));
        assertThrows(IllegalArgumentException.class, () -> b.adicionar(new AdicionalProduto(a, "extra", Dinheiro.valor("1"))));
    }

    @Test
    @DisplayName("clone profundo separa subcategorias mutáveis")
    void cloneProfundoSeparaSubcategoriasMutaveis() {
        Categoria subcategoria = combo();
        Categoria original = new Categoria("Raiz");
        original.adicionar(subcategoria);
        Categoria copia = original.clone();
        subcategoria.adicionar(lanche());
        assertEquals(new BigDecimal("33").setScale(2), copia.preco());
        ((Categoria) copia.getFilhos().get(0)).adicionar(bebida());
        assertEquals(new BigDecimal("58").setScale(2), original.preco());
        assertEquals(new BigDecimal("41").setScale(2), copia.preco());
    }

    @Test
    @DisplayName("consulta não permite alterar lista de filhos ou demanda")
    void consultaNaoPermiteAlterarListaDeFilhosOuDemanda() {
        Categoria categoria = combo();
        assertThrows(UnsupportedOperationException.class, () -> categoria.getFilhos().clear());
        assertThrows(UnsupportedOperationException.class, () -> categoria.unidades().clear());
    }

}
