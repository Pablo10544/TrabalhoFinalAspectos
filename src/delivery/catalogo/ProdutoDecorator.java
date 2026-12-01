package delivery.catalogo;

import java.util.Map;
import java.util.Objects;

public abstract class ProdutoDecorator implements ItemCatalogo {
    protected final ItemCatalogo item;
    protected ProdutoDecorator(ItemCatalogo item) { this.item = Objects.requireNonNull(item); }
    public ItemCatalogo getItem() { return item; }
    public Map<String, Integer> unidades() { return item.unidades(); }
    public abstract ProdutoDecorator clone();
}
