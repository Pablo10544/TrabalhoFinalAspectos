package delivery.validacao;

import delivery.operacao.EstoqueService;
import delivery.pedido.Pedido;
import java.util.Objects;

public final class ValidadorEstoque extends ValidadorPedido {
    private final EstoqueService estoque;
    public ValidadorEstoque(EstoqueService estoque) { this.estoque = Objects.requireNonNull(estoque); }
    protected void verificar(Pedido pedido) {
        if (!estoque.temDisponibilidade(pedido)) throw new ValidacaoException("Estoque insuficiente.");
    }
}
