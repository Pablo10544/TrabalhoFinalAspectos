package delivery.pedido;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.catalogo.*;
import delivery.comum.Dinheiro;
import java.util.ArrayList;
import java.util.List;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class PedidoBuilderTest {
    @Test
    @DisplayName("exige cliente e endereço antes de construir")
    void exigeClienteEEnderecoAntesDeConstruir() {
        assertThrows(IllegalStateException.class, () -> new PedidoBuilder().comItens(List.of(lanche())).build());
        assertThrows(IllegalStateException.class, () -> new PedidoBuilder().comCliente(COMUM).comItens(List.of(lanche())).build());
        assertThrows(IllegalStateException.class, () -> new PedidoBuilder().comEndereco(ENDERECO).comItens(List.of(lanche())).build());
    }

    @Test
    @DisplayName("rejeita lista vazia e combos sem produtos")
    void rejeitaListaVaziaECombosSemProdutos() {
        assertThrows(IllegalStateException.class, () -> new PedidoBuilder().comCliente(COMUM).comEndereco(ENDERECO).build());
        Categoria vazia = new Categoria("Vazia");
        Categoria raiz = new Categoria("Raiz"); raiz.adicionar(vazia);
        assertThrows(IllegalStateException.class, () -> new PedidoBuilder().comCliente(COMUM).comEndereco(ENDERECO).comItens(List.of(raiz)).build());
    }

    @Test
    @DisplayName("snapshot é capturado ao informar itens")
    void snapshotECapturadoAoInformarItens() {
        Categoria categoria = combo();
        List<ItemCatalogo> origem = new ArrayList<>(List.of(categoria));
        PedidoBuilder builder = new PedidoBuilder().comCliente(COMUM).comEndereco(ENDERECO).comItens(origem);
        origem.clear(); categoria.adicionar(lanche());
        assertEquals(new BigDecimal("33").setScale(2), builder.build().getSubtotal());
    }

    @Test
    @DisplayName("reutilizar builder cria pedidos independentes")
    void reutilizarBuilderCriaPedidosIndependentes() {
        PedidoBuilder builder = new PedidoBuilder().comCliente(COMUM).comEndereco(ENDERECO).comItens(List.of(combo()));
        Pedido primeiro = builder.build();
        Pedido segundo = builder.build();
        assertTrue(!primeiro.getId().equals(segundo.getId()));
        ((Categoria) primeiro.getItens().get(0)).adicionar(lanche());
        primeiro.aplicarDesconto(Dinheiro.valor("5"));
        assertEquals(new BigDecimal("33").setScale(2), segundo.getTotal());
    }

    @Test
    @DisplayName("constrói pedido expresso com frete e total coerentes")
    void constroiPedidoExpressoComFreteETotalCoerentes() {
        Pedido p = new PedidoBuilder().comCliente(VIP).comEndereco(ENDERECO).comItens(List.of(lanche()))
                .comFrete(Dinheiro.valor("12")).comModalidade(ModalidadeEntrega.EXPRESS).build();
        assertEquals(ModalidadeEntrega.EXPRESS, p.getModalidade());
        assertEquals(new BigDecimal("37").setScale(2), p.getTotal());
        assertEquals(Criado.class, p.getEstado().getClass());
    }

    @Test
    @DisplayName("cliente por ID cria cliente comum")
    void clientePorIdCriaClienteComum() {
        Pedido p = new PedidoBuilder().comCliente("id-123").comEndereco(ENDERECO).comItens(List.of(lanche())).build();
        assertEquals("id-123", p.getCliente().id()); assertTrue(!p.getCliente().vip());
    }

}
