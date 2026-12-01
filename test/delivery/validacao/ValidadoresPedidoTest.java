package delivery.validacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import delivery.comum.Dinheiro;
import delivery.config.ConfiguracaoDelivery;
import delivery.operacao.EstoqueService;
import delivery.pedido.*;
import java.util.ArrayList;
import java.util.List;
import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class ValidadoresPedidoTest {
    @Test
    @DisplayName("cadeia executa validadores em ordem")
    void cadeiaExecutaValidadoresEmOrdem() {
        List<String> passos = new ArrayList<>();
        ValidadorPedido a = gravar(passos, "A", false);
        a.setProximo(gravar(passos, "B", false)).setProximo(gravar(passos, "C", false));
        assertTrue(a.validar(pedido(lanche())));
        assertEquals(List.of("A", "B", "C"), passos);
    }

    @Test
    @DisplayName("primeira falha interrompe validadores seguintes")
    void primeiraFalhaInterrompeValidadoresSeguintes() {
        List<String> passos = new ArrayList<>();
        ValidadorPedido a = gravar(passos, "A", false);
        a.setProximo(gravar(passos, "B", true)).setProximo(gravar(passos, "C", false));
        assertThrows(ValidacaoException.class, () -> a.validar(pedido(lanche())));
        assertEquals(List.of("A", "B"), passos);
    }

    @Test
    @DisplayName("cadeia rejeita ciclos diretos e indiretos")
    void cadeiaRejeitaCiclosDiretosEIndiretos() {
        ValidadorPedido a = new ValidadorEndereco(); ValidadorPedido b = new ValidadorEndereco();
        a.setProximo(b);
        assertThrows(IllegalArgumentException.class, () -> a.setProximo(a));
        assertThrows(IllegalArgumentException.class, () -> b.setProximo(a));
    }

    @Test
    @DisplayName("validador de estoque considera a demanda agregada")
    void validadorDeEstoqueConsideraADemandaAgregada() {
        EstoqueService estoque = new EstoqueService(); estoque.repor("LANCHE", 1);
        ValidadorEstoque validador = new ValidadorEstoque(estoque);
        assertTrue(validador.validar(pedido(lanche())));
        assertThrows(ValidacaoException.class, () -> validador.validar(pedido(lanche(), lanche())));
        assertEquals(1, estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("validador de endereço rejeita dados incompletos")
    void validadorDeEnderecoRejeitaDadosIncompletos() {
        ValidadorEndereco validador = new ValidadorEndereco();
        assertTrue(validador.validar(pedido(lanche())));
        Pedido invalido = new PedidoBuilder().comCliente(COMUM).comEndereco(new Endereco("", "1", "123"))
                .comItens(List.of(lanche())).build();
        assertThrows(ValidacaoException.class, () -> validador.validar(invalido));
    }

    @Test
    @DisplayName("antifraude admite o limite exato e recusa um centavo acima")
    void antifraudeAdmiteOLimiteExatoERecusaUmCentavoAcima() {
        ConfiguracaoDelivery config = new ConfiguracaoDelivery(Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.valor("25"));
        ValidadorFraude validador = new ValidadorFraude(config);
        assertTrue(validador.validar(pedido(lanche())));
        Pedido acima = new PedidoBuilder().comCliente(COMUM).comEndereco(ENDERECO)
                .comItens(List.of(lanche())).comFrete(Dinheiro.valor("0.01")).build();
        assertThrows(ValidacaoException.class, () -> validador.validar(acima));
    }

    @Test
    @DisplayName("antifraude considera o desconto já aplicado")
    void antifraudeConsideraODescontoJaAplicado() {
        ValidadorFraude validador = new ValidadorFraude(new ConfiguracaoDelivery(Dinheiro.ZERO, Dinheiro.ZERO, Dinheiro.valor("20")));
        Pedido p = pedido(lanche()); p.aplicarDesconto(Dinheiro.valor("5"));
        assertTrue(validador.validar(p));
    }

    private static ValidadorPedido gravar(List<String> passos, String nome, boolean falhar) {
        return new ValidadorPedido() {
            protected void verificar(Pedido pedido) {
                passos.add(nome);
                if (falhar) throw new ValidacaoException(nome);
            }
        };
    }

}
