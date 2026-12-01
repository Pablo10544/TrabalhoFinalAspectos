package delivery.checkout;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.operacao.*;
import delivery.pagamento.*;
import delivery.pedido.*;
import delivery.validacao.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class ProcessadorPedidoTest {
    @Test
    @DisplayName("template valida antes de reservar e reserva antes de cobrar")
    void templateValidaAntesDeReservarEReservaAntesDeCobrar() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        EntregaService entrega = new EntregaService();
        CentralOperacoes central = central(estoque, entrega);
        List<String> passos = new ArrayList<>(); Pedido p = pedido(lanche());
        ValidadorPedido validador = new ValidadorPedido() {
            protected void verificar(Pedido pedido) {
                org.junit.jupiter.api.Assertions.assertTrue(!estoque.possuiReserva(pedido)); passos.add("validar");
            }
        };
        ProcessadorPedido processador = new ProcessadorPadrao(validador, fabrica(pedido -> {
            assertTrue(estoque.possuiReserva(pedido)); assertTrue(!pedido.isPagamentoConfirmado());
            passos.add("pagar"); return aprovado();
        }), central);
        processador.processar(p);
        assertEquals(List.of("validar", "pagar"), passos);
        assertTrue(p.isPagamentoConfirmado()); assertEquals(45, entrega.prazo(p));
    }

    @Test
    @DisplayName("recusa preserva estado Criado e desfaz a reserva")
    void recusaPreservaEstadoCriadoEDesfazAReserva() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        EntregaService entrega = new EntregaService(); Pedido p = pedido(lanche());
        ProcessadorPedido processador = new ProcessadorPadrao(new ValidadorEndereco(),
                fabrica(pedido -> Resultado.recusa("Negado")), central(estoque, entrega));
        assertThrows(IllegalStateException.class, () -> processador.processar(p));
        assertEquals(Criado.class, p.getEstado().getClass()); assertTrue(!p.isPagamentoConfirmado());
        assertEquals(1, estoque.disponivel("LANCHE")); assertEquals(0, entrega.prazo(p));
    }

    @Test
    @DisplayName("falha de validação impede reserva e chamada do gateway")
    void falhaDeValidacaoImpedeReservaEChamadaDoGateway() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        AtomicInteger chamadas = new AtomicInteger();
        ValidadorPedido validador = new ValidadorPedido() {
            protected void verificar(Pedido p) { throw new ValidacaoException("Bloqueado"); }
        };
        ProcessadorPedido processador = new ProcessadorPadrao(validador,
                fabrica(p -> { chamadas.incrementAndGet(); return aprovado(); }), central(estoque, new EntregaService()));
        assertThrows(ValidacaoException.class, () -> processador.processar(pedido(lanche())));
        assertEquals(0, chamadas.get()); assertEquals(1, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("pedido pago não pode ser reprocessado")
    void pedidoPagoNaoPodeSerReprocessado() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        AtomicInteger chamadas = new AtomicInteger(); Pedido p = pedido(lanche());
        ProcessadorPedido processador = new ProcessadorPadrao(new ValidadorEndereco(),
                fabrica(pedido -> { chamadas.incrementAndGet(); return aprovado(); }), central(estoque, new EntregaService()));
        processador.processar(p);
        assertThrows(IllegalStateException.class, () -> processador.processar(p));
        assertEquals(1, chamadas.get()); assertEquals(1, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("processador expresso rejeita pedido de outra modalidade antes de cobrar")
    void processadorExpressoRejeitaPedidoDeOutraModalidadeAntesDeCobrar() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        AtomicInteger chamadas = new AtomicInteger();
        ProcessadorPedido processador = new ProcessadorExpress(new ValidadorEndereco(),
                fabrica(p -> { chamadas.incrementAndGet(); return aprovado(); }), central(estoque, new EntregaService()));
        assertThrows(IllegalArgumentException.class, () -> processador.processar(pedido(lanche())));
        assertEquals(0, chamadas.get()); assertEquals(1, estoque.disponivel("LANCHE"));
    }

    private static CentralOperacoes central(EstoqueService estoque, EntregaService entrega) {
        return new CentralOperacoes(estoque, entrega, new NotificacaoService(msg -> { }));
    }
    private static FabricaGateway fabrica(GatewayPagamento gateway) {
        return new FabricaGateway() {
            protected GatewayPagamento criarGateway() { return gateway; }
        };
    }

}
