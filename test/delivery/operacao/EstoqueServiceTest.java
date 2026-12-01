package delivery.operacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Timeout;
import java.math.BigDecimal;

import delivery.pedido.Pedido;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class EstoqueServiceTest {
    @Test
    @DisplayName("SKU desconhecido tem saldo zero e reposição acumula")
    void skuDesconhecidoTemSaldoZeroEReposicaoAcumula() {
        EstoqueService estoque = new EstoqueService(); assertEquals(0, estoque.disponivel("LANCHE"));
        estoque.repor("LANCHE", 2); estoque.repor("LANCHE", 3);
        assertEquals(5, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("reposição inválida preserva saldo")
    void reposicaoInvalidaPreservaSaldo() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        assertThrows(IllegalArgumentException.class, () -> estoque.repor("LANCHE", 0));
        assertThrows(IllegalArgumentException.class, () -> estoque.repor("LANCHE", -1));
        assertThrows(IllegalArgumentException.class, () -> estoque.repor(" ", 1));
        assertEquals(2, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("reserva insuficiente de um SKU não consome os demais")
    void reservaInsuficienteDeUmSkuNaoConsomeOsDemais() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        Pedido p = pedido(combo());
        assertTrue(!estoque.temDisponibilidade(p));
        assertThrows(IllegalStateException.class, () -> estoque.reservar(p));
        assertEquals(2, estoque.disponivel("LANCHE")); assertTrue(!estoque.possuiReserva(p));
    }

    @Test
    @DisplayName("reserva desconta produtos repetidos uma única vez por pedido")
    void reservaDescontaProdutosRepetidosUmaUnicaVezPorPedido() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        Pedido p = pedido(lanche(), lanche());
        estoque.reservar(p); estoque.reservar(p);
        assertEquals(0, estoque.disponivel("LANCHE")); assertTrue(estoque.possuiReserva(p));
        assertTrue(estoque.temDisponibilidade(p));
    }

    @Test
    @DisplayName("liberação devolve reserva integral e pode ser repetida")
    void liberacaoDevolveReservaIntegralEPodeSerRepetida() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2); estoque.repor("BEBIDA", 1);
        Pedido p = pedido(combo()); estoque.reservar(p);
        estoque.liberar(p); estoque.liberar(p);
        assertEquals(2, estoque.disponivel("LANCHE")); assertEquals(1, estoque.disponivel("BEBIDA"));
        assertTrue(!estoque.possuiReserva(p));
    }

    @Test
    @DisplayName("conclusão consome estoque e liberação posterior não o devolve")
    void conclusaoConsomeEstoqueELiberacaoPosteriorNaoODevolve() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        Pedido p = pedido(lanche()); estoque.reservar(p); estoque.concluir(p); estoque.liberar(p);
        assertEquals(1, estoque.disponivel("LANCHE")); assertTrue(!estoque.possuiReserva(p));
    }

    @Test
    @DisplayName("reservas de pedidos distintos são liberadas separadamente")
    void reservasDePedidosDistintosSaoLiberadasSeparadamente() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 2);
        Pedido a = pedido(lanche()); Pedido b = pedido(lanche()); estoque.reservar(a); estoque.reservar(b);
        estoque.liberar(a);
        assertEquals(1, estoque.disponivel("LANCHE")); assertTrue(estoque.possuiReserva(b));
    }

    @Test
    @DisplayName("duas reservas simultâneas disputam uma unidade sem estoque negativo")
    @Timeout(10)
    void duasReservasSimultaneasDisputamUmaUnidadeSemEstoqueNegativo() {
        EstoqueService estoque = new EstoqueService();
        estoque.repor("LANCHE", 1);
        CountDownLatch inicio = new CountDownLatch(1);
        AtomicInteger aprovadas = new AtomicInteger();
        AtomicInteger recusadas = new AtomicInteger();
        AtomicReference<Throwable> inesperada = new AtomicReference<>();
        Runnable reservar = () -> {
            try {
                inicio.await();
                try { estoque.reservar(pedido(lanche())); aprovadas.incrementAndGet(); }
                catch (IllegalStateException e) { recusadas.incrementAndGet(); }
            } catch (Throwable e) { inesperada.set(e); }
        };
        Thread a = new Thread(reservar);
        Thread b = new Thread(reservar);
        a.start(); b.start(); inicio.countDown();
        try { a.join(5000); b.join(5000); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
        assertTrue(!a.isAlive() && !b.isAlive());
        if (inesperada.get() != null) throw new AssertionError(inesperada.get());
        assertEquals(1, aprovadas.get());
        assertEquals(1, recusadas.get());
        assertEquals(0, estoque.disponivel("LANCHE"));
    }

}
