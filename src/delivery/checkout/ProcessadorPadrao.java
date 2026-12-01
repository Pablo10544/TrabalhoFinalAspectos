package delivery.checkout;

import delivery.operacao.CentralOperacoes;
import delivery.pagamento.FabricaGateway;
import delivery.pedido.*;
import delivery.validacao.ValidadorPedido;

public final class ProcessadorPadrao extends ProcessadorPedido {
    public ProcessadorPadrao(ValidadorPedido v, FabricaGateway f, CentralOperacoes c) {
        super(v, f, c, ModalidadeEntrega.PADRAO);
    }
    protected void prepararEntrega(Pedido pedido) { central.prepararEntrega(pedido, 45); }
}
