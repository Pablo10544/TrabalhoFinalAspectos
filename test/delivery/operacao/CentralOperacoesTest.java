package delivery.operacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.notificacao.PushCanal;
import delivery.pedido.Pedido;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class CentralOperacoesTest {
    @Test
    @DisplayName("evento de pagamento reserva estoque sem duplicar operações")
    void eventoDePagamentoReservaEstoqueSemDuplicarOperacoes() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        PushCanal canal = new PushCanal();
        CentralOperacoes central = new CentralOperacoes(estoque, new EntregaService(), new NotificacaoService(canal));
        Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado()); central.coordenar(p); central.coordenar(p);
        assertEquals(1, estoque.disponivel("LANCHE")); assertEquals(1, canal.getMensagens().size());
        assertTrue(central.getEventos().stream().anyMatch(e -> e.startsWith("Estoque:")));
    }

    @Test
    @DisplayName("estado EmRota despacha e Entregue conclui consumo")
    void estadoEmrotaDespachaEEntregueConcluiConsumo() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        EntregaService entrega = new EntregaService();
        CentralOperacoes central = new CentralOperacoes(estoque, entrega, new NotificacaoService(msg -> { }));
        Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado()); central.coordenar(p); central.prepararEntrega(p, 45);
        p.avancar(); central.coordenar(p); assertTrue(entrega.foiDespachado(p));
        p.avancar(); central.coordenar(p);
        assertTrue(!estoque.possuiReserva(p)); assertEquals(1, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("cancelamento devolve a reserva e publica evento")
    void cancelamentoDevolveAReservaEPublicaEvento() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        CentralOperacoes central = new CentralOperacoes(estoque, new EntregaService(), new NotificacaoService(msg -> { }));
        Pedido p = pedido(lanche()); central.reservar(p); p.cancelar(); central.coordenar(p);
        assertEquals(1, estoque.disponivel("LANCHE")); assertTrue(!estoque.possuiReserva(p));
        assertTrue(central.getEventos().stream().anyMatch(e -> e.contains("Reserva liberada")));
        assertThrows(UnsupportedOperationException.class, () -> central.getEventos().clear());
    }

    @Test
    @DisplayName("registro de observador identifica destinatário, pedido e estado")
    void registroDeObservadorIdentificaDestinatarioPedidoEEstado() {
        RegistroPedidoObserver observer = new RegistroPedidoObserver("lojista"); Pedido p = pedido(lanche());
        p.inscrever(observer); p.cancelar();
        assertEquals(java.util.List.of("lojista: " + p.getId() + " -> Cancelado"), observer.getEventos());
        assertThrows(UnsupportedOperationException.class, () -> observer.getEventos().clear());
    }

}
