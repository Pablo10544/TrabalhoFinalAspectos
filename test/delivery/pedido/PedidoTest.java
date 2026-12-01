package delivery.pedido;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.catalogo.Categoria;
import delivery.comum.Dinheiro;
import delivery.pagamento.Resultado;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class PedidoTest {
    @Test
    @DisplayName("pedido novo não avança sem pagamento")
    void pedidoNovoNaoAvancaSemPagamento() {
        Pedido p = pedido(lanche());
        assertThrows(IllegalStateException.class, p::avancar);
        assertEquals(Criado.class, p.getEstado().getClass());
        assertTrue(!p.isPagamentoConfirmado());
    }

    @Test
    @DisplayName("pagamento recusado não muda estado ou registra pagamento")
    void pagamentoRecusadoNaoMudaEstadoOuRegistraPagamento() {
        Pedido p = pedido(lanche());
        assertThrows(IllegalArgumentException.class, () -> p.confirmarPagamento(Resultado.recusa("Saldo insuficiente")));
        assertEquals(Criado.class, p.getEstado().getClass());
        assertNull(p.getPagamento());
    }

    @Test
    @DisplayName("pagamento aprovado percorre estados e entrega é terminal")
    void pagamentoAprovadoPercorreEstadosEEntregaETerminal() {
        Pedido p = pedido(lanche());
        List<String> eventos = new ArrayList<>();
        p.inscrever(pedido -> eventos.add(pedido.getEstado().nome()));
        p.confirmarPagamento(aprovado()); p.avancar(); p.avancar();
        assertEquals(List.of("Pago", "EmRota", "Entregue"), eventos);
        assertThrows(IllegalStateException.class, p::avancar);
        assertThrows(IllegalStateException.class, p::cancelar);
    }

    @Test
    @DisplayName("cancelar pedido criado é terminal e impede pagamento")
    void cancelarPedidoCriadoETerminalEImpedePagamento() {
        Pedido p = pedido(lanche()); p.cancelar();
        assertEquals(Cancelado.class, p.getEstado().getClass());
        assertThrows(IllegalStateException.class, p::avancar);
        assertThrows(IllegalStateException.class, p::cancelar);
        assertThrows(IllegalStateException.class, () -> p.confirmarPagamento(aprovado()));
    }

    @Test
    @DisplayName("cancelamento após pagamento ou despacho é rejeitado")
    void cancelamentoAposPagamentoOuDespachoERejeitado() {
        Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado());
        assertThrows(IllegalStateException.class, p::cancelar);
        assertEquals(Pago.class, p.getEstado().getClass());
        p.avancar();
        assertThrows(IllegalStateException.class, p::cancelar);
        assertEquals(EmRota.class, p.getEstado().getClass());
    }

    @Test
    @DisplayName("desconto deve respeitar subtotal e congelar após pagamento")
    void descontoDeveRespeitarSubtotalECongelarAposPagamento() {
        Pedido p = pedido(lanche());
        assertThrows(IllegalArgumentException.class, () -> p.aplicarDesconto(Dinheiro.valor("26")));
        p.aplicarDesconto(Dinheiro.valor("25")); assertEquals(new BigDecimal("0").setScale(2), p.getTotal());
        p.confirmarPagamento(aprovado());
        assertThrows(IllegalStateException.class, () -> p.aplicarDesconto(Dinheiro.ZERO));
        assertThrows(IllegalStateException.class, () -> p.confirmarPagamento(aprovado()));
    }

    @Test
    @DisplayName("itens retornados não alteram preço ou demanda do pedido")
    void itensRetornadosNaoAlteramPrecoOuDemandaDoPedido() {
        Pedido p = pedido(combo());
        ((Categoria) p.getItens().get(0)).adicionar(lanche());
        assertEquals(new BigDecimal("33").setScale(2), p.getSubtotal());
        assertEquals(1, p.getItens().get(0).unidades().get("LANCHE"));
        assertThrows(UnsupportedOperationException.class, () -> p.getItens().clear());
    }

    @Test
    @DisplayName("inscrever duas vezes não duplica e desinscrever interrompe eventos")
    void inscreverDuasVezesNaoDuplicaEDesinscreverInterrompeEventos() {
        Pedido p = pedido(lanche()); AtomicInteger recebidos = new AtomicInteger();
        PedidoObserver observer = pedido -> recebidos.incrementAndGet();
        p.inscrever(observer); p.inscrever(observer); p.notificar();
        p.desinscrever(observer); p.cancelar();
        assertEquals(1, recebidos.get());
    }

    @Test
    @DisplayName("observador com falha não impede demais e registra erro consultável")
    void observadorComFalhaNaoImpedeDemaisERegistraErroConsultavel() {
        Pedido p = pedido(lanche()); AtomicInteger recebidos = new AtomicInteger();
        p.inscrever(pedido -> { throw new IllegalStateException("Serviço indisponível"); });
        p.inscrever(pedido -> recebidos.incrementAndGet());
        p.confirmarPagamento(aprovado());
        assertEquals(1, recebidos.get()); assertTrue(p.isPagamentoConfirmado());
        assertTrue(p.getFalhasNotificacao().get(0).contains("Serviço indisponível"));
        assertThrows(UnsupportedOperationException.class, () -> p.getFalhasNotificacao().clear());
    }

    @Test
    @DisplayName("observador pode se desinscrever durante notificação")
    void observadorPodeSeDesinscreverDuranteNotificacao() {
        Pedido p = pedido(lanche()); AtomicInteger recebidos = new AtomicInteger();
        PedidoObserver observer = new PedidoObserver() {
            public void atualizar(Pedido pedido) { recebidos.incrementAndGet(); pedido.desinscrever(this); }
        };
        p.inscrever(observer); p.notificar(); p.notificar();
        assertEquals(1, recebidos.get()); assertTrue(p.getFalhasNotificacao().isEmpty());
    }

}
