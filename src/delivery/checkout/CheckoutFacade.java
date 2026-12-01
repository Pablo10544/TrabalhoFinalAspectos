package delivery.checkout;

import delivery.carrinho.Carrinho;
import delivery.config.ConfiguracaoDelivery;
import delivery.pedido.*;
import delivery.promocao.CalculadoraDesconto;
import java.util.List;
import java.util.Objects;

/** Caso de uso: snapshot do carrinho, desconto, validação, pagamento e entrega. */
public final class CheckoutFacade {
    private final ProcessadorPedido processador;
    private final ConfiguracaoDelivery config;
    private final CalculadoraDesconto descontos;
    private final List<PedidoObserver> observadores;
    public CheckoutFacade(ProcessadorPedido processador, ConfiguracaoDelivery config,
                          CalculadoraDesconto descontos, PedidoObserver... observadores) {
        this.processador = Objects.requireNonNull(processador);
        this.config = Objects.requireNonNull(config);
        this.descontos = Objects.requireNonNull(descontos);
        this.observadores = List.of(observadores);
    }
    public Pedido finalizar(Carrinho carrinho, Cliente cliente, Endereco endereco) {
        Pedido pedido = new PedidoBuilder().comCliente(cliente).comEndereco(endereco)
                .comItens(carrinho.getItens()).comModalidade(processador.getModalidade())
                .comFrete(config.frete(processador.getModalidade())).build();
        pedido.aplicarDesconto(descontos.calcular(pedido));
        observadores.forEach(pedido::inscrever);
        processador.processar(pedido);
        return pedido;
    }
}
