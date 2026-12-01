package delivery.carrinho;

import delivery.catalogo.ItemCatalogo;

public final class AdicionarItem extends ComandoCarrinho {
    private final ItemCatalogo item;
    public AdicionarItem(Carrinho carrinho, ItemCatalogo item) { super(carrinho); this.item = item.clone(); }
    protected void alterar() { carrinho.adicionar(item); }
}
