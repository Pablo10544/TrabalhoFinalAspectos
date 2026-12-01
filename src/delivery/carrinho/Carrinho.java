package delivery.carrinho;

import delivery.catalogo.ItemCatalogo;
import delivery.comum.Dinheiro;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Carrinho {
    private final UUID origem = UUID.randomUUID();
    private final List<ItemCatalogo> itens = new ArrayList<>();
    public void adicionar(ItemCatalogo item) { itens.add(item.clone()); }
    public void remover(int indice) { itens.remove(indice); }
    public List<ItemCatalogo> getItens() { return itens.stream().map(ItemCatalogo::clone).toList(); }
    public BigDecimal total() { return itens.stream().map(ItemCatalogo::preco).reduce(Dinheiro.ZERO, BigDecimal::add); }
    public CarrinhoMemento salvar() { return new CarrinhoMemento(origem, itens); }
    public void restaurar(CarrinhoMemento memento) {
        if (!origem.equals(memento.origem())) throw new IllegalArgumentException("Snapshot pertence a outro carrinho.");
        List<ItemCatalogo> copia = memento.copiarItens();
        itens.clear();
        itens.addAll(copia);
    }
}
