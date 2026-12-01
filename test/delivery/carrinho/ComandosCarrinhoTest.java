package delivery.carrinho;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.catalogo.Categoria;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class ComandosCarrinhoTest {
    @Test
    @DisplayName("adicionar pode ser desfeito e executado novamente")
    void adicionarPodeSerDesfeitoEExecutadoNovamente() {
        Carrinho c = new Carrinho();
        Comando comando = new AdicionarItem(c, lanche());
        comando.executar();
        assertEquals(new BigDecimal("25").setScale(2), c.total());
        comando.desfazer();
        assertEquals(new BigDecimal("0").setScale(2), c.total());
        comando.executar();
        assertEquals(new BigDecimal("25").setScale(2), c.total());
    }

    @Test
    @DisplayName("remover e desfazer recupera conteúdo e ordem")
    void removerEDesfazerRecuperaConteudoEOrdem() {
        Carrinho c = carrinho(lanche(), bebida());
        Comando comando = new RemoverItem(c, 0);
        comando.executar();
        assertEquals(new BigDecimal("8").setScale(2), c.total());
        comando.desfazer();
        assertEquals("Hambúrguer", c.getItens().get(0).getNome());
        assertEquals(new BigDecimal("33").setScale(2), c.total());
    }

    @Test
    @DisplayName("comando captura o produto ao ser criado")
    void comandoCapturaOProdutoAoSerCriado() {
        Categoria categoria = combo();
        Carrinho c = new Carrinho();
        Comando comando = new AdicionarItem(c, categoria);
        categoria.adicionar(lanche());
        comando.executar();
        assertEquals(new BigDecimal("33").setScale(2), c.total());
    }

    @Test
    @DisplayName("execução dupla e desfazer sem executar são rejeitados")
    void execucaoDuplaEDesfazerSemExecutarSaoRejeitados() {
        Carrinho c = new Carrinho();
        Comando comando = new AdicionarItem(c, lanche());
        assertThrows(IllegalStateException.class, comando::desfazer);
        comando.executar();
        assertThrows(IllegalStateException.class, comando::executar);
        assertEquals(new BigDecimal("25").setScale(2), c.total());
        comando.desfazer();
        assertThrows(IllegalStateException.class, comando::desfazer);
    }

    @Test
    @DisplayName("invocador desfaz alterações em ordem inversa")
    void invocadorDesfazAlteracoesEmOrdemInversa() {
        Carrinho c = new Carrinho();
        PainelCarrinho painel = new PainelCarrinho();
        painel.executar(new AdicionarItem(c, lanche()));
        painel.executar(new AdicionarItem(c, bebida()));
        painel.executar(new RemoverItem(c, 0));
        assertTrue(painel.desfazer()); assertEquals(new BigDecimal("33").setScale(2), c.total());
        assertTrue(painel.desfazer()); assertEquals(new BigDecimal("25").setScale(2), c.total());
        assertTrue(painel.desfazer()); assertEquals(new BigDecimal("0").setScale(2), c.total());
        assertTrue(!painel.desfazer());
    }

    @Test
    @DisplayName("comando que falha não entra no histórico do invocador")
    void comandoQueFalhaNaoEntraNoHistoricoDoInvocador() {
        PainelCarrinho painel = new PainelCarrinho();
        Carrinho c = carrinho(lanche());
        assertThrows(IndexOutOfBoundsException.class, () -> painel.executar(new RemoverItem(c, 9)));
        assertEquals(0, painel.getQuantidadeComandos());
        assertEquals(new BigDecimal("25").setScale(2), c.total());
    }

}
