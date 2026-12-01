package delivery.integracao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;

import delivery.carrinho.*;
import delivery.catalogo.*;
import delivery.checkout.*;
import delivery.comum.Dinheiro;
import delivery.config.ConfiguracaoDelivery;
import delivery.notificacao.*;
import delivery.operacao.*;
import delivery.pagamento.*;
import delivery.pedido.*;
import delivery.promocao.*;
import delivery.validacao.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Cenários de integração entre os serviços do backend. */
@Tag("integracao")
public final class CheckoutIntegracaoTest {
    private static final Cliente VIP = new Cliente("vip", "Ana", true);
    private static final Cliente COMUM = new Cliente("comum", "Bruno", false);
    private static final Endereco ENDERECO = new Endereco("Rua das Flores", "100", "01001-000");
    @Test
    @DisplayName("checkout PIX padrão calcula total, reserva e prepara entrega")
    void checkoutPixPadraoCalculaTotalReservaEPreparaEntrega() {
        Fixture f = new Fixture();
        Pedido p = f.checkout(false, f.pix, semDesconto()).finalizar(carrinho(lanche()), COMUM, ENDERECO);
        assertEquals(new BigDecimal("31.00").setScale(2), p.getTotal());
        assertEquals(Pago.class, p.getEstado().getClass());
        assertEquals(9, f.estoque.disponivel("LANCHE"));
        assertTrue(f.estoque.possuiReserva(p));
        assertEquals(45, f.entrega.prazo(p));
        assertEquals(1, f.apiPix.getChamadas());
    }

    @Test
    @DisplayName("checkout expresso combina combo, adicional, cupom e cartão")
    void checkoutExpressoCombinaComboAdicionalCupomECartao() {
        Fixture f = new Fixture();
        Categoria combo = combo();
        ItemCatalogo extra = new AdicionalProduto(combo, "queijo", Dinheiro.valor("3.00"));
        Pedido p = f.checkout(true, new FabricaCartao(), cupom()).finalizar(carrinho(extra), VIP, ENDERECO);
        assertEquals(new BigDecimal("36.00").setScale(2), p.getSubtotal());
        assertEquals(new BigDecimal("3.60").setScale(2), p.getDesconto());
        assertEquals(new BigDecimal("12.00").setScale(2), p.getFrete());
        assertEquals(new BigDecimal("44.40").setScale(2), p.getTotal());
        assertEquals(20, f.entrega.prazo(p));
        assertEquals(9, f.estoque.disponivel("BEBIDA"));
        assertTrue(p.getPagamento().transacao().startsWith("CARD-"));
    }

    @Test
    @DisplayName("endereço inválido interrompe checkout antes da reserva e cobrança")
    void enderecoInvalidoInterrompeCheckoutAntesDaReservaECobranca() {
        Fixture f = new Fixture();
        assertThrows(ValidacaoException.class, () -> f.checkout(false, f.pix, semDesconto())
                .finalizar(carrinho(lanche()), COMUM, new Endereco("", "1", "123")));
        assertEquals(0, f.apiPix.getChamadas());
        assertEquals(10, f.estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("estoque insuficiente não cobra")
    void estoqueInsuficienteNaoCobra() {
        Fixture f = new Fixture();
        Produto ausente = new Produto("AUSENTE", "Produto indisponível", Dinheiro.valor("10"));
        assertThrows(ValidacaoException.class, () -> f.checkout(false, f.pix, semDesconto())
                .finalizar(carrinho(ausente), COMUM, ENDERECO));
        assertEquals(0, f.apiPix.getChamadas());
    }

    @Test
    @DisplayName("quantidades repetidas dentro do combo são somadas")
    void quantidadesRepetidasDentroDoComboSaoSomadas() {
        Fixture f = new Fixture();
        Categoria combo = new Categoria("Combo grande");
        for (int i = 0; i < 11; i++) combo.adicionar(lanche());
        assertThrows(ValidacaoException.class, () -> f.checkout(false, f.pix, semDesconto())
                .finalizar(carrinho(combo), COMUM, ENDERECO));
        assertEquals(10, f.estoque.disponivel("LANCHE"));
        assertEquals(0, f.apiPix.getChamadas());
    }

    @Test
    @DisplayName("antifraude considera total com frete e bloqueia sem cobrar")
    void antifraudeConsideraTotalComFreteEBloqueiaSemCobrar() {
        Fixture f = new Fixture();
        Produto caro = new Produto("LANCHE", "Pedido de alto valor", Dinheiro.valor("5000.00"));
        assertThrows(ValidacaoException.class, () -> f.checkout(false, f.pix, semDesconto())
                .finalizar(carrinho(caro), COMUM, ENDERECO));
        assertEquals(0, f.apiPix.getChamadas());
        assertEquals(10, f.estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("cartão recusado libera todos os itens da reserva")
    void cartaoRecusadoLiberaTodosOsItensDaReserva() {
        Fixture f = new Fixture();
        assertThrows(IllegalStateException.class, () -> f.checkout(false, new FabricaCartao(new ApiCartao(false)), semDesconto())
                .finalizar(carrinho(combo()), COMUM, ENDERECO));
        assertEquals(10, f.estoque.disponivel("LANCHE"));
        assertEquals(10, f.estoque.disponivel("BEBIDA"));
        assertEquals(0, f.push.getMensagens().size());
    }

    @Test
    @DisplayName("PIX indisponível libera reserva")
    void pixIndisponivelLiberaReserva() {
        Fixture f = new Fixture();
        assertThrows(IllegalStateException.class, () -> f.checkout(false, new FabricaPix(new ApiPix(false)), semDesconto())
                .finalizar(carrinho(lanche()), COMUM, ENDERECO));
        assertEquals(10, f.estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("exceção inesperada do gateway também libera reserva")
    void excecaoInesperadaDoGatewayTambemLiberaReserva() {
        Fixture f = new Fixture();
        FabricaGateway quebrada = new FabricaGateway() {
            protected GatewayPagamento criarGateway() {
                return p -> { throw new IllegalStateException("Falha no transporte."); };
            }
        };
        assertThrows(IllegalStateException.class, () -> f.checkout(false, quebrada, semDesconto())
                .finalizar(carrinho(lanche()), COMUM, ENDERECO));
        assertEquals(10, f.estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("ciclo Pago, EmRota, Entregue despacha e conclui consumo")
    void cicloPagoEmrotaEntregueDespachaEConcluiConsumo() {
        Fixture f = new Fixture();
        RegistroPedidoObserver lojista = new RegistroPedidoObserver("lojista");
        Pedido p = f.checkout(false, f.pix, semDesconto(), lojista).finalizar(carrinho(lanche()), COMUM, ENDERECO);
        p.avancar();
        assertEquals(EmRota.class, p.getEstado().getClass());
        assertTrue(f.entrega.foiDespachado(p));
        assertThrows(IllegalStateException.class, p::cancelar);
        p.avancar();
        assertEquals(Entregue.class, p.getEstado().getClass());
        assertTrue(!f.estoque.possuiReserva(p));
        assertEquals(9, f.estoque.disponivel("LANCHE"));
        assertEquals(3, f.push.getMensagens().size());
        assertEquals(3, lojista.getEventos().size());
        assertThrows(IllegalStateException.class, p::avancar);
        assertThrows(IllegalStateException.class, p::cancelar);
    }

    @Test
    @DisplayName("falha em observador não impede outros nem desfaz pagamento")
    void falhaEmObservadorNaoImpedeOutrosNemDesfazPagamento() {
        Fixture f = new Fixture();
        AtomicInteger recebidos = new AtomicInteger();
        Pedido p = f.checkout(false, f.pix, semDesconto(),
                pedido -> { throw new IllegalStateException("Consumidor indisponível"); },
                pedido -> recebidos.incrementAndGet()).finalizar(carrinho(lanche()), COMUM, ENDERECO);
        assertTrue(p.isPagamentoConfirmado());
        assertEquals(1, recebidos.get());
        assertEquals(1, p.getFalhasNotificacao().size());
        assertEquals(1, f.push.getMensagens().size());
        assertEquals(9, f.estoque.disponivel("LANCHE"));
    }

    @Test
    @DisplayName("notificar novamente não duplica reserva nem mensagem de transporte")
    void notificarNovamenteNaoDuplicaReservaNemMensagemDeTransporte() {
        Fixture f = new Fixture();
        Pedido p = f.checkout(false, f.pix, semDesconto()).finalizar(carrinho(lanche()), COMUM, ENDERECO);
        p.notificar();
        p.notificar();
        assertEquals(9, f.estoque.disponivel("LANCHE"));
        assertEquals(1, f.push.getMensagens().size());
    }

    private static Produto lanche() { return new Produto("LANCHE", "Hambúrguer", Dinheiro.valor("25")); }
    private static Produto bebida() { return new Produto("BEBIDA", "Suco", Dinheiro.valor("8")); }
    private static Categoria combo() {
        Categoria c = new Categoria("Combo"); c.adicionar(lanche()); c.adicionar(bebida()); return c;
    }
    private static Carrinho carrinho(ItemCatalogo... itens) {
        Carrinho c = new Carrinho(); for (ItemCatalogo item : itens) c.adicionar(item); return c;
    }
    private static Pedido pedido(ItemCatalogo... itens) { return pedido(COMUM, itens); }
    private static Pedido pedido(Cliente cliente, ItemCatalogo... itens) {
        return new PedidoBuilder().comCliente(cliente).comEndereco(ENDERECO).comItens(List.of(itens)).build();
    }
    private static DescontoStrategy semDesconto() { return p -> Dinheiro.ZERO; }
    private static DescontoCupom cupom() { return new DescontoCupom(new BigDecimal("0.10"), Dinheiro.valor("30"), true); }
    private static final class Fixture {
        final ConfiguracaoDelivery config = ConfiguracaoDelivery.padrao();
        final EstoqueService estoque = new EstoqueService();
        final EntregaService entrega = new EntregaService();
        final PushCanal push = new PushCanal();
        final CentralOperacoes central = new CentralOperacoes(estoque, entrega, new NotificacaoService(push));
        final ValidadorPedido validadores = new ValidadorEstoque(estoque);
        final ApiPix apiPix = new ApiPix();
        final FabricaPix pix = new FabricaPix(apiPix);
        Fixture() {
            estoque.repor("LANCHE", 10); estoque.repor("BEBIDA", 10);
            validadores.setProximo(new ValidadorEndereco()).setProximo(new ValidadorFraude(config));
        }
        CheckoutFacade checkout(boolean express, FabricaGateway gateway, DescontoStrategy desconto, PedidoObserver... observers) {
            ProcessadorPedido processador = express ? new ProcessadorExpress(validadores, gateway, central)
                    : new ProcessadorPadrao(validadores, gateway, central);
            return new CheckoutFacade(processador, config, new CalculadoraDesconto(desconto), observers);
        }
    }
}
