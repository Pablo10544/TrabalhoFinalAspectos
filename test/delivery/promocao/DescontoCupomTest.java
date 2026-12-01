package delivery.promocao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import delivery.comum.Dinheiro;
import delivery.pedido.*;
import java.math.BigDecimal;
import java.util.List;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class DescontoCupomTest {
    @Test
    @DisplayName("mínimo é inclusivo e cupom VIP rejeita cliente comum")
    void minimoEInclusivoECupomVipRejeitaClienteComum() {
        DescontoCupom cupom = new DescontoCupom(new BigDecimal("0.10"), Dinheiro.valor("25"), true);
        assertEquals(new BigDecimal("2.50").setScale(2), cupom.calcular(pedido(VIP, lanche())));
        assertEquals(new BigDecimal("0").setScale(2), cupom.calcular(pedido(COMUM, lanche())));
        assertEquals(new BigDecimal("0").setScale(2), cupom.calcular(pedido(VIP, bebida())));
    }

    @Test
    @DisplayName("cupom público beneficia cliente comum")
    void cupomPublicoBeneficiaClienteComum() {
        DescontoCupom cupom = new DescontoCupom(new BigDecimal("0.20"), Dinheiro.ZERO, false);
        assertEquals(new BigDecimal("5").setScale(2), cupom.calcular(pedido(COMUM, lanche())));
    }

    @Test
    @DisplayName("frete não ajuda a atingir mínimo nem recebe desconto")
    void freteNaoAjudaAAtingirMinimoNemRecebeDesconto() {
        Pedido p = new PedidoBuilder().comCliente(VIP).comEndereco(ENDERECO).comItens(List.of(lanche()))
                .comFrete(Dinheiro.valor("12")).build();
        assertEquals(new BigDecimal("0").setScale(2), new DescontoCupom(new BigDecimal("0.10"), Dinheiro.valor("30"), true).calcular(p));
        assertEquals(new BigDecimal("2.50").setScale(2), new DescontoCupom(new BigDecimal("0.10"), Dinheiro.ZERO, true).calcular(p));
    }

    @Test
    @DisplayName("taxas extremas e arredondamento respeitam centavos")
    void taxasExtremasEArredondamentoRespeitamCentavos() {
        assertEquals(new BigDecimal("25").setScale(2), new DescontoCupom(BigDecimal.ONE, Dinheiro.ZERO, false).calcular(pedido(lanche())));
        assertEquals(new BigDecimal("0").setScale(2), new DescontoCupom(BigDecimal.ZERO, Dinheiro.ZERO, false).calcular(pedido(lanche())));
        assertEquals(new BigDecimal("0.01").setScale(2), new DescontoCupom(new BigDecimal("0.05"), Dinheiro.ZERO, false)
                .calcular(pedido(new delivery.catalogo.Produto("P", "Pequeno", Dinheiro.valor("0.10")))));
    }

    @Test
    @DisplayName("rejeita taxa inválida e valor mínimo negativo")
    void rejeitaTaxaInvalidaEValorMinimoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new DescontoCupom(new BigDecimal("1.1"), Dinheiro.ZERO, false));
        assertThrows(IllegalArgumentException.class, () -> new DescontoCupom(new BigDecimal("-0.1"), Dinheiro.ZERO, false));
        assertThrows(IllegalArgumentException.class, () -> new DescontoCupom(BigDecimal.ONE, new BigDecimal("-1"), false));
    }

}
