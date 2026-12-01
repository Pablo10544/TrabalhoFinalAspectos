package delivery.pagamento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.pedido.Pedido;
import java.util.concurrent.atomic.AtomicInteger;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class FabricaGatewayTest {
    @Test
    @DisplayName("fábrica é lazy e conserva o proxy para preservar idempotência")
    void fabricaELazyEConservaOProxyParaPreservarIdempotencia() {
        AtomicInteger criacoes = new AtomicInteger();
        FabricaGateway fabrica = new FabricaGateway() {
            protected GatewayPagamento criarGateway() { criacoes.incrementAndGet(); return p -> aprovado(); }
        };
        assertEquals(0, criacoes.get());
        assertTrue(fabrica.obterGateway() instanceof GatewayProxy);
        assertTrue(fabrica.obterGateway() == fabrica.obterGateway());
        assertEquals(1, criacoes.get());
    }

    @Test
    @DisplayName("fábricas concretas escolhem API correta e protegem cobrança repetida")
    void fabricasConcretasEscolhemApiCorretaEProtegemCobrancaRepetida() {
        ApiPix pix = new ApiPix(); ApiCartao cartao = new ApiCartao();
        FabricaGateway fabricaPix = new FabricaPix(pix); FabricaGateway fabricaCartao = new FabricaCartao(cartao);
        Pedido p = pedido(lanche());
        assertTrue(fabricaPix.obterGateway().pagar(p).transacao().startsWith("PIX-"));
        fabricaPix.obterGateway().pagar(p);
        assertTrue(fabricaCartao.obterGateway().pagar(pedido(lanche())).transacao().startsWith("CARD-"));
        assertEquals(1, pix.getChamadas()); assertEquals(1, cartao.getChamadas());
    }

}
