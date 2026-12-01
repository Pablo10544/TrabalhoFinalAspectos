package delivery.carrinho;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.catalogo.Categoria;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class CarrinhoTest {
    @Test
    @DisplayName("carrinho vazio tem total zero")
    void carrinhoVazioTemTotalZero() {
        assertEquals(new BigDecimal("0").setScale(2), new Carrinho().total());
    }

    @Test
    @DisplayName("adicionar clona o catálogo e consultas retornam cópias")
    void adicionarClonaOCatalogoEConsultasRetornamCopias() {
        Categoria origem = combo();
        Carrinho c = carrinho(origem);
        origem.adicionar(lanche());
        ((Categoria) c.getItens().get(0)).adicionar(lanche());
        assertEquals(new BigDecimal("33").setScale(2), c.total());
        assertThrows(UnsupportedOperationException.class, () -> c.getItens().clear());
    }

    @Test
    @DisplayName("remoção por índice preserva os demais itens")
    void remocaoPorIndicePreservaOsDemaisItens() {
        Carrinho c = carrinho(lanche(), bebida(), lanche());
        c.remover(1);
        assertEquals(new BigDecimal("50").setScale(2), c.total());
        assertEquals(2, c.getItens().size());
    }

    @Test
    @DisplayName("remoção inválida não modifica conteúdo")
    void remocaoInvalidaNaoModificaConteudo() {
        Carrinho c = carrinho(lanche());
        assertThrows(IndexOutOfBoundsException.class, () -> c.remover(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> c.remover(1));
        assertEquals(new BigDecimal("25").setScale(2), c.total());
    }

    @Test
    @DisplayName("snapshot profundo pode ser restaurado várias vezes")
    void snapshotProfundoPodeSerRestauradoVariasVezes() {
        Carrinho c = carrinho(combo());
        CarrinhoMemento snapshot = c.salvar();
        c.adicionar(lanche());
        c.restaurar(snapshot);
        assertEquals(new BigDecimal("33").setScale(2), c.total());
        c.remover(0);
        c.restaurar(snapshot);
        assertEquals(new BigDecimal("33").setScale(2), c.total());
    }

    @Test
    @DisplayName("snapshot de carrinho vazio restaura vazio")
    void snapshotDeCarrinhoVazioRestauraVazio() {
        Carrinho c = new Carrinho();
        CarrinhoMemento snapshot = c.salvar();
        c.adicionar(lanche());
        c.restaurar(snapshot);
        assertTrue(c.getItens().isEmpty());
    }

    @Test
    @DisplayName("snapshot de outro carrinho é rejeitado sem perda dos itens")
    void snapshotDeOutroCarrinhoERejeitadoSemPerdaDosItens() {
        Carrinho a = carrinho(lanche());
        Carrinho b = carrinho(bebida());
        assertThrows(IllegalArgumentException.class, () -> b.restaurar(a.salvar()));
        assertEquals(new BigDecimal("8").setScale(2), b.total());
    }

}
