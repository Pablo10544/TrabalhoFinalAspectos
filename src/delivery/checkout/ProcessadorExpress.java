package delivery.checkout;

import delivery.operacao.CentralOperacoes;
import delivery.pagamento.FabricaGateway;
import delivery.pedido.*;
import delivery.validacao.ValidadorPedido;

public final class ProcessadorExpress extends ProcessadorPedido {
    public ProcessadorExpress(ValidadorPedido v, FabricaGateway f, CentralOperacoes c) {
        super(v, f, c, ModalidadeEntrega.EXPRESS);
    }
    protected void prepararEntrega(Pedido pedido) { central.prepararEntrega(pedido, 20); }
}
