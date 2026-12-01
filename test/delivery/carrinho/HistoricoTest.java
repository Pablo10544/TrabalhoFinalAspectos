package delivery.carrinho;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class HistoricoTest {
    @Test
    @DisplayName("desfazer histórico vazio retorna false")
    void desfazerHistoricoVazioRetornaFalse() {
        assertTrue(!new Historico().desfazer());
    }

    @Test
    @DisplayName("histórico desfaz em LIFO sem executar comandos novamente")
    void historicoDesfazEmLifoSemExecutarComandosNovamente() {
        Historico historico = new Historico();
        List<String> eventos = new ArrayList<>();
        for (String nome : List.of("primeiro", "segundo")) {
            historico.registrar(new Comando() {
                public void executar() { throw new AssertionError("Histórico não deve executar."); }
                public void desfazer() { eventos.add(nome); }
            });
        }
        assertTrue(historico.desfazer());
        assertTrue(historico.desfazer());
        assertEquals(List.of("segundo", "primeiro"), eventos);
        assertEquals(0, historico.tamanho());
    }

    @Test
    @DisplayName("falha ao desfazer mantém comando para nova tentativa")
    void falhaAoDesfazerMantemComandoParaNovaTentativa() {
        Historico historico = new Historico();
        historico.registrar(new Comando() {
            public void executar() { }
            public void desfazer() { throw new IllegalStateException("Falha ao restaurar"); }
        });
        assertThrows(IllegalStateException.class, historico::desfazer);
        assertEquals(1, historico.tamanho());
    }

}
