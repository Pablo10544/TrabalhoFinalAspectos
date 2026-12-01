package delivery.operacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.notificacao.*;
import delivery.pedido.Pedido;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class NotificacaoServiceTest {
    @Test
    @DisplayName("mesmo pedido e estado gera uma mensagem")
    void mesmoPedidoEEstadoGeraUmaMensagem() {
        List<String> mensagens = new ArrayList<>(); NotificacaoService servico = new NotificacaoService(mensagens::add);
        Pedido p = pedido(lanche()); servico.notificar(p); servico.notificar(p);
        assertEquals(1, mensagens.size()); assertTrue(mensagens.get(0).contains(p.getId()));
        assertTrue(mensagens.get(0).contains("Criado"));
    }

    @Test
    @DisplayName("novo estado ou novo pedido gera nova mensagem")
    void novoEstadoOuNovoPedidoGeraNovaMensagem() {
        List<String> mensagens = new ArrayList<>(); NotificacaoService servico = new NotificacaoService(mensagens::add);
        Pedido p = pedido(lanche()); servico.notificar(p); p.confirmarPagamento(aprovado()); servico.notificar(p);
        servico.notificar(pedido(lanche()));
        assertEquals(3, mensagens.size());
    }

    @Test
    @DisplayName("transporte com falha admite nova tentativa sem marcar como enviado")
    void transporteComFalhaAdmiteNovaTentativaSemMarcarComoEnviado() {
        AtomicInteger tentativas = new AtomicInteger();
        NotificacaoService servico = new NotificacaoService(msg -> {
            if (tentativas.incrementAndGet() == 1) throw new IllegalStateException("Falha no canal");
        });
        Pedido p = pedido(lanche());
        assertThrows(IllegalStateException.class, () -> servico.notificar(p));
        servico.notificar(p); servico.notificar(p);
        assertEquals(2, tentativas.get());
    }

    @Test
    @DisplayName("canais mantêm histórico independente e somente leitura")
    void canaisMantemHistoricoIndependenteESomenteLeitura() {
        EmailCanal email = new EmailCanal(); PushCanal push = new PushCanal();
        email.transmitir("Primeiro"); push.transmitir("Segundo");
        assertEquals(List.of("[E-mail] Primeiro"), email.getMensagens());
        assertEquals(List.of("[Push] Segundo"), push.getMensagens());
        assertThrows(UnsupportedOperationException.class, () -> email.getMensagens().clear());
        assertThrows(UnsupportedOperationException.class, () -> push.getMensagens().clear());
    }

}
