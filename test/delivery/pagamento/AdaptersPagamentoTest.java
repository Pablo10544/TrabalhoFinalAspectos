package delivery.pagamento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.pedido.Pedido;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class AdaptersPagamentoTest {
    @Test
    @DisplayName("PIX traduz cobrança em resultado aprovado com transação")
    void pixTraduzCobrancaEmResultadoAprovadoComTransacao() {
        ApiPix api = new ApiPix();
        Pedido p = pedido(lanche());
        Resultado resultado = new PixAdapter(api).pagar(p);
        assertTrue(resultado.aprovado()); assertTrue(resultado.transacao().startsWith("PIX-"));
        assertEquals(1, api.getChamadas()); assertTrue(!p.isPagamentoConfirmado());
    }

    @Test
    @DisplayName("PIX traduz indisponibilidade em recusa")
    void pixTraduzIndisponibilidadeEmRecusa() {
        ApiPix api = new ApiPix(false);
        Resultado resultado = new PixAdapter(api).pagar(pedido(lanche()));
        assertTrue(!resultado.aprovado()); assertTrue(resultado.mensagem().contains("indisponível"));
        assertEquals(1, api.getChamadas());
    }

    @Test
    @DisplayName("cartão traduz autorização e recusa da API")
    void cartaoTraduzAutorizacaoERecusaDaApi() {
        ApiCartao aprova = new ApiCartao();
        Resultado aprovado = new CartaoAdapter(aprova).pagar(pedido(lanche()));
        assertTrue(aprovado.aprovado()); assertTrue(aprovado.transacao().startsWith("CARD-"));
        ApiCartao recusa = new ApiCartao(false);
        Resultado recusado = new CartaoAdapter(recusa).pagar(pedido(lanche()));
        assertTrue(!recusado.aprovado()); assertEquals("", recusado.transacao());
        assertEquals(1, aprova.getChamadas()); assertEquals(1, recusa.getChamadas());
    }

    @Test
    @DisplayName("resultado aprovado exige identificador de transação")
    void resultadoAprovadoExigeIdentificadorDeTransacao() {
        assertThrows(IllegalArgumentException.class, () -> new Resultado(true, " ", "ok"));
        assertThrows(IllegalArgumentException.class, () -> new Resultado(true, null, "ok"));
        assertTrue(!Resultado.recusa("Negado").aprovado());
    }

}
