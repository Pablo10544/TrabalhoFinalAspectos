package delivery.promocao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.comum.Dinheiro;
import delivery.pedido.Pedido;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class DescontoFidelidadeTest {
    @Test
    @DisplayName("VIP recebe cinco por cento do subtotal")
    void vipRecebeCincoPorCentoDoSubtotal() {
        assertEquals(new BigDecimal("1.65").setScale(2), new DescontoFidelidade().calcular(pedido(VIP, combo())));
        assertEquals(new BigDecimal("0").setScale(2), new DescontoFidelidade().calcular(pedido(COMUM, combo())));
    }

    @Test
    @DisplayName("calcular não modifica o desconto do pedido")
    void calcularNaoModificaODescontoDoPedido() {
        Pedido p = pedido(VIP, lanche());
        p.aplicarDesconto(Dinheiro.valor("2"));
        assertEquals(new BigDecimal("1.25").setScale(2), new DescontoFidelidade().calcular(p));
        assertEquals(new BigDecimal("2").setScale(2), p.getDesconto());
    }

}
