package delivery.pagamento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Timeout;
import java.math.BigDecimal;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class GatewayProxyTest {
    @Test
    @DisplayName("aprovação repetida reutiliza a transação sem nova chamada")
    void aprovacaoRepetidaReutilizaATransacaoSemNovaChamada() {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> { chamadas.incrementAndGet(); return aprovado(); });
        Pedido p = pedido(lanche()); Resultado primeiro = proxy.pagar(p);
        assertTrue(primeiro == proxy.pagar(p));
        p.confirmarPagamento(primeiro);
        assertTrue(primeiro == proxy.pagar(p));
        assertEquals(1, chamadas.get());
    }

    @Test
    @DisplayName("pedidos diferentes não compartilham a mesma chave de cobrança")
    void pedidosDiferentesNaoCompartilhamAMesmaChaveDeCobranca() {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> { chamadas.incrementAndGet(); return aprovado(); });
        proxy.pagar(pedido(lanche())); proxy.pagar(pedido(lanche()));
        assertEquals(2, chamadas.get());
    }

    @Test
    @DisplayName("recusa não é armazenada e admite nova tentativa")
    void recusaNaoEArmazenadaEAdmiteNovaTentativa() {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> chamadas.incrementAndGet() == 1 ? Resultado.recusa("Tente novamente") : aprovado());
        Pedido p = pedido(lanche());
        assertTrue(!proxy.pagar(p).aprovado()); assertTrue(proxy.pagar(p).aprovado());
        proxy.pagar(p); assertEquals(2, chamadas.get());
    }

    @Test
    @DisplayName("exceção do gateway não impede nova tentativa")
    void excecaoDoGatewayNaoImpedeNovaTentativa() {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> {
            if (chamadas.incrementAndGet() == 1) throw new IllegalStateException("Timeout");
            return aprovado();
        });
        Pedido p = pedido(lanche());
        assertThrows(IllegalStateException.class, () -> proxy.pagar(p));
        assertTrue(proxy.pagar(p).aprovado()); assertEquals(2, chamadas.get());
    }

    @Test
    @DisplayName("mudança de total após cobrar é rejeitada")
    void mudancaDeTotalAposCobrarERejeitada() {
        GatewayProxy proxy = new GatewayProxy(p -> aprovado());
        Pedido p = pedido(lanche()); proxy.pagar(p);
        p.aplicarDesconto(Dinheiro.valor("1"));
        assertThrows(IllegalStateException.class, () -> proxy.pagar(p));
    }

    @Test
    @DisplayName("estado cancelado ou pagamento confirmado fora do proxy não é cobrado")
    void estadoCanceladoOuPagamentoConfirmadoForaDoProxyNaoECobrado() {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> { chamadas.incrementAndGet(); return aprovado(); });
        Pedido cancelado = pedido(lanche()); cancelado.cancelar();
        Pedido pago = pedido(lanche()); pago.confirmarPagamento(aprovado());
        assertThrows(IllegalStateException.class, () -> proxy.pagar(cancelado));
        assertThrows(IllegalStateException.class, () -> proxy.pagar(pago));
        assertEquals(0, chamadas.get());
    }

    @Test
    @DisplayName("duas chamadas simultâneas ao mesmo pedido cobram uma única vez")
    @Timeout(10)
    void duasChamadasSimultaneasAoMesmoPedidoCobramUmaUnicaVez() throws Exception {
        AtomicInteger chamadas = new AtomicInteger();
        GatewayProxy proxy = new GatewayProxy(p -> { chamadas.incrementAndGet(); return aprovado(); });
        Pedido p = pedido(lanche()); CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Callable<Resultado> pagar = () -> { inicio.await(); return proxy.pagar(p); };
        try {
            Future<Resultado> a = pool.submit(pagar); Future<Resultado> b = pool.submit(pagar);
            inicio.countDown();
            assertTrue(a.get(5, TimeUnit.SECONDS) == b.get(5, TimeUnit.SECONDS));
            assertEquals(1, chamadas.get());
        } finally { pool.shutdownNow(); }
    }

}
