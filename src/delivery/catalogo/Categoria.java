package delivery.catalogo;

import delivery.comum.Dinheiro;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Composite: uma categoria pode ser vendida como um combo com subcombos. */
public final class Categoria implements ItemCatalogo {
    private final String nome;
    private final List<ItemCatalogo> filhos = new ArrayList<>();
    public Categoria(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Categoria sem nome.");
        this.nome = nome;
    }
    public void adicionar(ItemCatalogo item) {
        Objects.requireNonNull(item);
        if (contem(item, this)) throw new IllegalArgumentException("Ciclo no catálogo.");
        filhos.add(item);
    }
    private static boolean contem(ItemCatalogo item, ItemCatalogo alvo) {
        if (item == alvo) return true;
        if (item instanceof Categoria categoria) {
            return categoria.filhos.stream().anyMatch(f -> contem(f, alvo));
        }
        if (item instanceof ProdutoDecorator decorado) return contem(decorado.getItem(), alvo);
        return false;
    }
    public void remover(ItemCatalogo item) {
        if (!filhos.remove(item)) throw new IllegalArgumentException("Item não pertence à categoria.");
    }
    public List<ItemCatalogo> getFilhos() { return Collections.unmodifiableList(filhos); }
    public String getNome() { return nome; }
    public BigDecimal preco() {
        return filhos.stream().map(ItemCatalogo::preco).reduce(Dinheiro.ZERO, BigDecimal::add);
    }
    public Map<String, Integer> unidades() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        filhos.forEach(f -> f.unidades().forEach((codigo, quantidade) -> resultado.merge(codigo, quantidade, Math::addExact)));
        return Map.copyOf(resultado);
    }
    public Categoria clone() {
        Categoria copia = new Categoria(nome);
        filhos.forEach(f -> copia.adicionar(f.clone()));
        return copia;
    }
}
