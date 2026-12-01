package delivery.checkout;

import delivery.operacao.CentralOperacoes;
import delivery.pagamento.FabricaGateway;
import delivery.pagamento.Resultado;
import delivery.pedido.*;
import delivery.validacao.ValidadorPedido;
import java.util.Objects;

/** Template Method: valida, reserva, paga e prepara entrega, nessa ordem. */
public abstract class ProcessadorPedido {
    private final ValidadorPedido validadores;
    private final FabricaGateway fabricaGateway;
    protected final CentralOperacoes central;
    private final ModalidadeEntrega modalidade;
    protected ProcessadorPedido(ValidadorPedido validadores, FabricaGateway fabricaGateway,
                               CentralOperacoes central, ModalidadeEntrega modalidade) {
        this.validadores = Objects.requireNonNull(validadores);
        this.fabricaGateway = Objects.requireNonNull(fabricaGateway);
        this.central = Objects.requireNonNull(central);
        this.modalidade = Objects.requireNonNull(modalidade);
    }
    public final ModalidadeEntrega getModalidade() { return modalidade; }
    public final void processar(Pedido pedido) {
        if (!(pedido.getEstado() instanceof Criado) || pedido.isPagamentoConfirmado())
            throw new IllegalStateException("Somente pedidos novos podem ser processados.");
        if (pedido.getModalidade() != modalidade) throw new IllegalArgumentException("Modalidade de entrega incompatível.");
        validar(pedido);
        central.reservar(pedido);
        pedido.inscrever(central);
        try {
            pagar(pedido);
            prepararEntrega(pedido);
        } catch (RuntimeException e) {
            if (!pedido.isPagamentoConfirmado()) central.liberar(pedido);
            throw e;
        }
    }
    protected void validar(Pedido pedido) { validadores.validar(pedido); }
    protected void pagar(Pedido pedido) {
        Resultado resultado = fabricaGateway.obterGateway().pagar(pedido);
        if (!resultado.aprovado()) throw new IllegalStateException("Pagamento recusado: " + resultado.mensagem());
        pedido.confirmarPagamento(resultado);
    }
    protected abstract void prepararEntrega(Pedido pedido);
}
