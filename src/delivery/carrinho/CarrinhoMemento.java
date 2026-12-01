package delivery.carrinho;

import delivery.catalogo.ItemCatalogo;
import java.util.List;
import java.util.UUID;

/** Snapshot opaco: somente o pacote do originador acessa os dados. */
public final class CarrinhoMemento {
    private final UUID origem;
    private final List<ItemCatalogo> snapshot;
    CarrinhoMemento(UUID origem, List<ItemCatalogo> itens) {
        this.origem = origem;
        snapshot = itens.stream().map(ItemCatalogo::clone).toList();
    }
    UUID origem() { return origem; }
    List<ItemCatalogo> copiarItens() { return snapshot.stream().map(ItemCatalogo::clone).toList(); }
}
