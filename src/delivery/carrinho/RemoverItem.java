package delivery.carrinho;

public final class RemoverItem extends ComandoCarrinho {
    private final int indice;
    public RemoverItem(Carrinho carrinho, int indice) { super(carrinho); this.indice = indice; }
    protected void alterar() { carrinho.remover(indice); }
}
