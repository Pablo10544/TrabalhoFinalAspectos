package delivery.operacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.pedido.Pedido;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class EntregaServiceTest {
    @Test
    @DisplayName("preparação exige pagamento e prazo positivo")
    void preparacaoExigePagamentoEPrazoPositivo() {
        EntregaService entrega = new EntregaService(); Pedido p = pedido(lanche());
        assertThrows(IllegalStateException.class, () -> entrega.preparar(p, 45));
        p.confirmarPagamento(aprovado());
        assertThrows(IllegalStateException.class, () -> entrega.preparar(p, 0));
        assertThrows(IllegalStateException.class, () -> entrega.preparar(p, -1));
        assertEquals(0, entrega.prazo(p));
    }

    @Test
    @DisplayName("preparação repetida preserva o primeiro prazo")
    void preparacaoRepetidaPreservaOPrimeiroPrazo() {
        EntregaService entrega = new EntregaService(); Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado());
        entrega.preparar(p, 45); entrega.preparar(p, 20);
        assertEquals(45, entrega.prazo(p)); assertTrue(!entrega.foiDespachado(p));
    }

    @Test
    @DisplayName("despacho exige estado EmRota e preparação prévia")
    void despachoExigeEstadoEmrotaEPreparacaoPrevia() {
        EntregaService entrega = new EntregaService(); Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado());
        entrega.preparar(p, 45);
        assertThrows(IllegalStateException.class, () -> entrega.despachar(p));
        Pedido semPreparo = pedido(lanche()); semPreparo.confirmarPagamento(aprovado()); semPreparo.avancar();
        assertThrows(IllegalStateException.class, () -> entrega.despachar(semPreparo));
    }

    @Test
    @DisplayName("despacho válido é idempotente")
    void despachoValidoEIdempotente() {
        EntregaService entrega = new EntregaService();
        CentralOperacoes central = new CentralOperacoes(new EstoqueService(), entrega, new NotificacaoService(msg -> { }));
        Pedido p = pedido(lanche()); p.confirmarPagamento(aprovado()); entrega.preparar(p, 45); p.avancar();
        entrega.despachar(p); int eventos = central.getEventos().size(); entrega.despachar(p);
        assertTrue(entrega.foiDespachado(p)); assertEquals(eventos, central.getEventos().size());
        assertEquals(2, eventos);
    }

}
