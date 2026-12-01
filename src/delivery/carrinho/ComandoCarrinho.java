package delivery.carrinho;

import java.util.Objects;

abstract class ComandoCarrinho implements Comando {
    protected final Carrinho carrinho;
    private CarrinhoMemento anterior;
    ComandoCarrinho(Carrinho carrinho) { this.carrinho = Objects.requireNonNull(carrinho); }
    public final void executar() {
        if (anterior != null) throw new IllegalStateException("Comando já executado.");
        CarrinhoMemento snapshot = carrinho.salvar();
        alterar();
        anterior = snapshot;
    }
    protected abstract void alterar();
    public final void desfazer() {
        if (anterior == null) throw new IllegalStateException("Comando não executado.");
        carrinho.restaurar(anterior);
        anterior = null;
    }
}
